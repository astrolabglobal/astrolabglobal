package com.example.network

import android.content.Context
import android.net.Uri
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

data class LaptopServerInfo(
  val port: Int,
  val urls: List<String>,
  val pin: String,
  val primaryUrl: String,
)

/**
 * Lightweight, session-scoped HTTP server that runs inside the Parent phone app
 * ONLY while the "Upload from Connected Laptop" dialog is open.
 * Accepts Google Pay statement PDF files directly from a laptop browser over
 * Wi-Fi, USB tethering, or USB cable (`adb forward tcp:<port> tcp:<port>`),
 * validates a per-session 6-digit PIN and PDF header, and saves the file into
 * app-private internal storage so Master DB can scan it reliably anytime.
 */
class LaptopPdfUploadServer(
  private val context: Context,
  private val onPdfUploaded: (uriString: String, displayName: String) -> Unit,
  private val onError: (String) -> Unit = {},
) {
  private val running = AtomicBoolean(false)
  private var serverSocket: ServerSocket? = null
  private val executor = Executors.newCachedThreadPool()
  private val pin: String = (100_000 + SecureRandom().nextInt(900_000)).toString()

  fun start(preferredPort: Int = DEFAULT_PORT): LaptopServerInfo {
    stop()
    val socket = try {
      ServerSocket(preferredPort)
    } catch (_: Exception) {
      ServerSocket(0)
    }
    serverSocket = socket
    running.set(true)

    val actualPort = socket.localPort
    val ips = discoverLocalIpv4Addresses()
    val urls = ips.map { "http://$it:$actualPort" }
    val primary = urls.firstOrNull() ?: "http://localhost:$actualPort"

    executor.execute {
      while (running.get()) {
        val client = try {
          socket.accept()
        } catch (_: Exception) {
          break
        }
        executor.execute { handleClient(client) }
      }
    }

    return LaptopServerInfo(
      port = actualPort,
      urls = urls,
      pin = pin,
      primaryUrl = primary,
    )
  }

  fun stop() {
    running.set(false)
    try {
      serverSocket?.close()
    } catch (_: Exception) {
      // Ignore close race
    }
    serverSocket = null
  }

  fun shutdown() {
    stop()
    executor.shutdownNow()
  }

  private fun handleClient(socket: Socket) {
    socket.use { client ->
      try {
        client.soTimeout = 30_000
        val input = BufferedInputStream(client.getInputStream())
        val output = client.getOutputStream()

        val headerText = readHeaders(input) ?: return
        val lines = headerText.split("\r\n").filter { it.isNotEmpty() }
        if (lines.isEmpty()) return

        val requestLine = lines.first().split(" ")
        if (requestLine.size < 2) return
        val method = requestLine[0].uppercase()
        val path = requestLine[1].substringBefore("?")

        val headers = mutableMapOf<String, String>()
        for (i in 1 until lines.size) {
          val colon = lines[i].indexOf(':')
          if (colon > 0) {
            headers[lines[i].substring(0, colon).trim().lowercase()] =
              lines[i].substring(colon + 1).trim()
          }
        }

        when {
          method == "GET" && (path == "/" || path == "/index.html") -> {
            sendHtml(output, 200, "OK", buildUploadPageHtml())
          }
          method == "GET" && path == "/health" -> {
            sendPlain(output, 200, "OK", "ok")
          }
          method == "POST" && path == "/upload" -> {
            handleUpload(input, output, headers)
          }
          else -> {
            sendHtml(
              output,
              404,
              "Not Found",
              buildResultPageHtml(
                success = false,
                title = "Page Not Found / पेज नहीं मिला",
                detail = "Please open the main upload page.",
              ),
            )
          }
        }
      } catch (e: Exception) {
        onError(e.message ?: "Upload connection interrupted")
      }
    }
  }

  private fun handleUpload(
    input: BufferedInputStream,
    output: OutputStream,
    headers: Map<String, String>,
  ) {
    val contentType = headers["content-type"].orEmpty()
    val boundary = extractBoundary(contentType)
    if (boundary == null) {
      sendHtml(
        output,
        400,
        "Bad Request",
        buildResultPageHtml(
          success = false,
          title = "Invalid Request / अमान्य अनुरोध",
          detail = "Expected multipart/form-data file upload.",
        ),
      )
      return
    }

    val contentLength = headers["content-length"]?.toIntOrNull() ?: -1
    if (contentLength <= 0 || contentLength > MAX_UPLOAD_BYTES) {
      sendHtml(
        output,
        413,
        "Payload Too Large",
        buildResultPageHtml(
          success = false,
          title = "File Too Large / फ़ाइल बहुत बड़ी है",
          detail = "Maximum allowed Google Pay PDF size is 25 MB.",
        ),
      )
      return
    }

    val body = readExactBytes(input, contentLength)
    if (body == null) {
      sendHtml(
        output,
        400,
        "Bad Request",
        buildResultPageHtml(
          success = false,
          title = "Incomplete Upload / अपलोड अधूरा रहा",
          detail = "The connection ended before the entire PDF arrived. Please retry.",
        ),
      )
      return
    }

    val parts = parseMultipartParts(body, boundary)
    val submittedPin = parts.firstOrNull { it.name == "pin" }
      ?.data
      ?.toString(StandardCharsets.UTF_8)
      ?.trim()
      .orEmpty()

    if (!constantTimeEquals(submittedPin, pin)) {
      sendHtml(
        output,
        403,
        "Forbidden",
        buildResultPageHtml(
          success = false,
          title = "Incorrect PIN / गलत पिन",
          detail = "Please enter the exact 6-digit Upload PIN shown on your Android phone.",
        ),
      )
      return
    }

    val filePart = parts.firstOrNull { it.name == "pdf" && it.data.isNotEmpty() }
    if (filePart == null) {
      sendHtml(
        output,
        400,
        "Bad Request",
        buildResultPageHtml(
          success = false,
          title = "No PDF Selected / कोई PDF नहीं चुनी गई",
          detail = "Please select your Google Pay payment statement PDF file.",
        ),
      )
      return
    }

    if (!isPdfBytes(filePart.data)) {
      sendHtml(
        output,
        400,
        "Bad Request",
        buildResultPageHtml(
          success = false,
          title = "Invalid PDF File / अमान्य PDF फ़ाइल",
          detail = "Only valid PDF files starting with %PDF- are accepted.",
        ),
      )
      return
    }

    val safeName = sanitizePdfFileName(filePart.fileName)
    val storageDir = File(context.filesDir, PDF_STORAGE_DIR).apply { mkdirs() }
    val targetFile = File(storageDir, "${System.currentTimeMillis()}_$safeName")
    targetFile.writeBytes(filePart.data)

    val fileUri = Uri.fromFile(targetFile).toString()
    onPdfUploaded(fileUri, safeName)

    sendHtml(
      output,
      200,
      "OK",
      buildResultPageHtml(
        success = true,
        title = "Uploaded to Master DB / मास्टर DB में अपलोड हो गया",
        detail = "${escapeHtml(safeName)} (${filePart.data.size / 1024} KB) is saved on your phone.",
      ),
    )
  }

  private fun readHeaders(input: BufferedInputStream): String? {
    val buffer = ByteArrayOutputStream()
    var prev3 = -1
    var prev2 = -1
    var prev1 = -1
    while (buffer.size() < MAX_HEADER_BYTES) {
      val b = input.read()
      if (b == -1) return null
      buffer.write(b)
      if (prev3 == '\r'.code && prev2 == '\n'.code && prev1 == '\r'.code && b == '\n'.code) {
        return buffer.toByteArray().toString(StandardCharsets.ISO_8859_1)
      }
      prev3 = prev2
      prev2 = prev1
      prev1 = b
    }
    return null
  }

  private fun readExactBytes(input: BufferedInputStream, length: Int): ByteArray? {
    val result = ByteArray(length)
    var offset = 0
    while (offset < length) {
      val count = input.read(result, offset, length - offset)
      if (count <= 0) return null
      offset += count
    }
    return result
  }

  private fun sendHtml(output: OutputStream, statusCode: Int, statusText: String, html: String) {
    val body = html.toByteArray(StandardCharsets.UTF_8)
    val header = buildString {
      append("HTTP/1.1 $statusCode $statusText\r\n")
      append("Content-Type: text/html; charset=UTF-8\r\n")
      append("Content-Length: ${body.size}\r\n")
      append("Cache-Control: no-store\r\n")
      append("X-Content-Type-Options: nosniff\r\n")
      append("Connection: close\r\n\r\n")
    }.toByteArray(StandardCharsets.ISO_8859_1)
    output.write(header)
    output.write(body)
    output.flush()
  }

  private fun sendPlain(output: OutputStream, statusCode: Int, statusText: String, text: String) {
    val body = text.toByteArray(StandardCharsets.UTF_8)
    val header = buildString {
      append("HTTP/1.1 $statusCode $statusText\r\n")
      append("Content-Type: text/plain; charset=UTF-8\r\n")
      append("Content-Length: ${body.size}\r\n")
      append("Connection: close\r\n\r\n")
    }.toByteArray(StandardCharsets.ISO_8859_1)
    output.write(header)
    output.write(body)
    output.flush()
  }

  private fun buildUploadPageHtml(): String {
    return """
      <!DOCTYPE html>
      <html lang="en">
      <head>
        <meta charset="utf-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1" />
        <title>Astrolab△E · Triangle of Life · Upload Google Pay PDF</title>
        <style>
          body { font-family: system-ui, -apple-system, sans-serif; background: #F6EBDC; color: #2B1810; margin: 0; padding: 24px; }
          .card { max-width: 480px; margin: 24px auto; background: #FFFBF5; border: 1.5px solid #C8A882; border-radius: 18px; padding: 24px; box-shadow: 0 8px 24px rgba(92,53,34,0.12); }
          h1 { font-size: 21px; margin: 0 0 4px; color: #5C3522; }
          .hi { color: #C96A12; font-weight: 600; font-size: 15px; margin: 0 0 14px; }
          label { display: block; font-size: 13px; font-weight: 600; margin: 14px 0 6px; color: #4A2C1D; }
          input[type="text"], input[type="file"] { width: 100%; box-sizing: border-box; padding: 12px; border-radius: 10px; border: 1.5px solid #C8A882; background: #fff; font-size: 15px; }
          button { width: 100%; margin-top: 18px; padding: 14px; border: none; border-radius: 12px; background: #C96A12; color: #fff; font-size: 15px; font-weight: 700; cursor: pointer; }
          button:hover { background: #A8540D; }
          .hint { font-size: 12px; color: #6E5142; margin-top: 12px; line-height: 1.45; }
        </style>
      </head>
      <body>
        <div class="card">
          <h1>Upload Google Pay Statement PDF</h1>
          <div class="hi">लैपटॉप से Google Pay स्टेटमेंट PDF मास्टर DB में अपलोड करें</div>
          <form action="/upload" method="post" enctype="multipart/form-data">
            <label for="pin">6-Digit Upload PIN (shown on phone / फ़ोन पर दिखाया गया पिन)</label>
            <input id="pin" name="pin" type="text" inputmode="numeric" maxlength="6" placeholder="e.g. 482910" required />
            <label for="pdf">Select Google Pay Statement PDF (PDF फ़ाइल चुनें)</label>
            <input id="pdf" name="pdf" type="file" accept="application/pdf,.pdf" required />
            <button type="submit">Upload to Master DB · मास्टर DB में अपलोड करें</button>
          </form>
          <p class="hint">
            Keep the Astrolab△E (Triangle of Life) upload dialog open on your phone until the upload finishes.<br/>
            अपलोड पूरा होने तक अपने फ़ोन पर Astrolab△E (Triangle of Life) का अपलोड डायलॉग खुला रखें।
          </p>
        </div>
      </body>
      </html>
    """.trimIndent()
  }

  private fun buildResultPageHtml(success: Boolean, title: String, detail: String): String {
    val accent = if (success) "#1E7F43" else "#B4451E"
    return """
      <!DOCTYPE html>
      <html lang="en">
      <head>
        <meta charset="utf-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1" />
        <title>Astrolab△E · Triangle of Life · Upload Status</title>
        <style>
          body { font-family: system-ui, -apple-system, sans-serif; background: #F6EBDC; color: #2B1810; margin: 0; padding: 24px; }
          .card { max-width: 480px; margin: 36px auto; background: #FFFBF5; border: 2px solid $accent; border-radius: 18px; padding: 24px; text-align: center; }
          h1 { font-size: 20px; color: $accent; margin: 0 0 10px; }
          p { font-size: 14px; color: #4A2C1D; margin: 0 0 20px; }
          a { display: inline-block; padding: 12px 18px; border-radius: 10px; background: #5C3522; color: #fff; text-decoration: none; font-weight: 600; font-size: 14px; }
        </style>
      </head>
      <body>
        <div class="card">
          <h1>${escapeHtml(title)}</h1>
          <p>$detail</p>
          <a href="/">Upload Another PDF · एक और PDF अपलोड करें</a>
        </div>
      </body>
      </html>
    """.trimIndent()
  }

  companion object {
    const val DEFAULT_PORT = 8765
    const val PDF_STORAGE_DIR = "uploaded_pdfs"
    private const val MAX_HEADER_BYTES = 32 * 1024
    const val MAX_UPLOAD_BYTES = 25 * 1024 * 1024

    internal data class MultipartPart(
      val name: String,
      val fileName: String,
      val data: ByteArray,
    )

    internal fun extractBoundary(contentType: String): String? {
      if (!contentType.contains("multipart/form-data", ignoreCase = true)) return null
      val match = Regex("boundary=(?:\"([^\"]+)\"|([^;\\s]+))", RegexOption.IGNORE_CASE)
        .find(contentType) ?: return null
      return match.groupValues[1].ifBlank { match.groupValues[2] }.takeIf { it.isNotBlank() }
    }

    internal fun parseMultipartParts(body: ByteArray, boundary: String): List<MultipartPart> {
      val delimiter = "--$boundary".toByteArray(StandardCharsets.ISO_8859_1)
      val headerEndMarker = "\r\n\r\n".toByteArray(StandardCharsets.ISO_8859_1)
      val parts = mutableListOf<MultipartPart>()
      var pos = indexOfBytes(body, delimiter, 0)
      while (pos >= 0) {
        val afterDelim = pos + delimiter.size
        if (afterDelim + 1 < body.size &&
          body[afterDelim] == '-'.code.toByte() &&
          body[afterDelim + 1] == '-'.code.toByte()
        ) {
          break
        }
        val partStart = if (afterDelim + 1 < body.size &&
          body[afterDelim] == '\r'.code.toByte() &&
          body[afterDelim + 1] == '\n'.code.toByte()
        ) {
          afterDelim + 2
        } else {
          afterDelim
        }
        val nextPos = indexOfBytes(body, delimiter, partStart)
        if (nextPos < 0) break

        var partEnd = nextPos
        if (partEnd >= 2 &&
          body[partEnd - 2] == '\r'.code.toByte() &&
          body[partEnd - 1] == '\n'.code.toByte()
        ) {
          partEnd -= 2
        }

        val headerEnd = indexOfBytes(body, headerEndMarker, partStart)
        if (headerEnd in partStart until partEnd) {
          val headersStr = body.copyOfRange(partStart, headerEnd)
            .toString(StandardCharsets.UTF_8)
          val dataBytes = body.copyOfRange(headerEnd + headerEndMarker.size, partEnd)
          val name = Regex("name=\"([^\"]+)\"").find(headersStr)?.groupValues?.get(1).orEmpty()
          val fileName = Regex("filename=\"([^\"]*)\"").find(headersStr)?.groupValues?.get(1).orEmpty()
          if (name.isNotBlank()) {
            parts.add(MultipartPart(name = name, fileName = fileName, data = dataBytes))
          }
        }
        pos = nextPos
      }
      return parts
    }

    internal fun isPdfBytes(bytes: ByteArray): Boolean {
      return bytes.size >= 5 &&
        bytes[0] == '%'.code.toByte() &&
        bytes[1] == 'P'.code.toByte() &&
        bytes[2] == 'D'.code.toByte() &&
        bytes[3] == 'F'.code.toByte() &&
        bytes[4] == '-'.code.toByte()
    }

    internal fun sanitizePdfFileName(rawName: String): String {
      val base = rawName.substringAfterLast('/').substringAfterLast('\\').trim()
      val cleaned = base.replace(Regex("[^a-zA-Z0-9._\\- ]"), "_")
        .replace(Regex("\\s+"), "_")
        .take(100)
        .ifBlank { "gpay_statement_laptop.pdf" }
      return if (cleaned.endsWith(".pdf", ignoreCase = true)) cleaned else "$cleaned.pdf"
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
      val aBytes = a.toByteArray(StandardCharsets.UTF_8)
      val bBytes = b.toByteArray(StandardCharsets.UTF_8)
      return MessageDigest.isEqual(aBytes, bBytes)
    }

    private fun escapeHtml(raw: String): String {
      return raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")
    }

    private fun indexOfBytes(haystack: ByteArray, needle: ByteArray, fromIndex: Int): Int {
      if (needle.isEmpty() || fromIndex < 0) return -1
      val limit = haystack.size - needle.size
      var i = fromIndex
      while (i <= limit) {
        var matched = true
        for (j in needle.indices) {
          if (haystack[i + j] != needle[j]) {
            matched = false
            break
          }
        }
        if (matched) return i
        i++
      }
      return -1
    }

    private fun discoverLocalIpv4Addresses(): List<String> {
      val prioritized = mutableListOf<Pair<Int, String>>()
      try {
        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return emptyList()
        for (iface in interfaces) {
          if (!iface.isUp || iface.isLoopback) continue
          val name = iface.name.lowercase()
          val priority = when {
            name.contains("wlan") -> 1
            name.contains("rndis") || name.contains("usb") || name.contains("ncm") -> 2
            name.contains("eth") -> 3
            name.contains("ap") -> 4
            else -> 5
          }
          for (addr in iface.inetAddresses) {
            if (addr is Inet4Address && !addr.isLoopbackAddress) {
              val host = addr.hostAddress ?: continue
              prioritized.add(priority to host)
            }
          }
        }
      } catch (_: Exception) {
        // Ignore interface enumeration errors
      }
      return prioritized.sortedBy { it.first }.map { it.second }.distinct()
    }
  }
}
