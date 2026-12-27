package com.example.astrology

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.UUID

data class VastuWorkVideo(
  val id: String,
  val title: String,
  val note: String = "",
  val filePath: String,
  val sizeBytes: Long = 0L,
  val addedAtMillis: Long = System.currentTimeMillis(),
) {
  val sizeLabel: String
    get() = formatSizeLabel(sizeBytes)

  companion object {
    fun formatSizeLabel(bytes: Long): String {
      if (bytes <= 0L) return "Video"
      val mb = bytes.toDouble() / (1024.0 * 1024.0)
      return if (mb >= 1.0) {
        String.format(Locale.US, "%.1f MB", mb)
      } else {
        val kb = (bytes / 1024.0).coerceAtLeast(1.0)
        String.format(Locale.US, "%.0f KB", kb)
      }
    }

    fun encodeList(videos: List<VastuWorkVideo>): String {
      val array = JSONArray()
      for (v in videos) {
        array.put(
          JSONObject().apply {
            put("id", v.id)
            put("title", v.title)
            put("note", v.note)
            put("filePath", v.filePath)
            put("sizeBytes", v.sizeBytes)
            put("addedAtMillis", v.addedAtMillis)
          },
        )
      }
      return array.toString()
    }

    fun decodeList(raw: String): List<VastuWorkVideo> {
      if (raw.isBlank()) return emptyList()
      return runCatching {
        val array = JSONArray(raw)
        buildList {
          for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val filePath = obj.optString("filePath").trim()
            if (id.isBlank() || filePath.isBlank()) continue
            add(
              VastuWorkVideo(
                id = id,
                title = obj.optString("title").ifBlank { "Vastu Work Video ${i + 1}" },
                note = obj.optString("note"),
                filePath = filePath,
                sizeBytes = obj.optLong("sizeBytes", 0L),
                addedAtMillis = obj.optLong("addedAtMillis", 0L),
              ),
            )
          }
        }
      }.getOrDefault(emptyList())
    }

    fun resolveDisplayName(context: Context, uri: Uri): String {
      return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
          val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
          if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
      }.getOrNull()?.substringBeforeLast('.')?.takeIf { it.isNotBlank() } ?: "Vastu Work Video"
    }

    fun copyToInternalStorage(
      context: Context,
      uri: Uri,
      title: String,
      note: String,
    ): VastuWorkVideo? {
      return runCatching {
        val dir = File(context.filesDir, "vastu_videos").apply { mkdirs() }
        val id = UUID.randomUUID().toString()
        val ext = when (context.contentResolver.getType(uri)?.lowercase(Locale.US)) {
          "video/webm" -> "webm"
          "video/3gpp" -> "3gp"
          "video/quicktime" -> "mov"
          else -> "mp4"
        }
        val destFile = File(dir, "vastu_$id.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
          destFile.outputStream().use { output ->
            input.copyTo(output)
          }
        } ?: return null

        val safeTitle = title.trim().ifBlank { resolveDisplayName(context, uri) }
        VastuWorkVideo(
          id = id,
          title = safeTitle,
          note = note.trim(),
          filePath = destFile.absolutePath,
          sizeBytes = destFile.length(),
          addedAtMillis = System.currentTimeMillis(),
        )
      }.getOrNull()
    }

    fun deleteFile(video: VastuWorkVideo) {
      runCatching {
        val file = File(video.filePath)
        if (file.exists()) file.delete()
      }
    }

    /**
     * Saves one or multiple Vastu work videos to the public Downloads/Astrolabe_Vastu_Videos folder.
     * Uses zero-permission MediaStore.Downloads on API 29+. Returns count saved.
     */
    fun saveVideosToDownloads(context: Context, videos: List<VastuWorkVideo>): Int {
      var savedCount = 0
      val resolver = context.contentResolver
      for (video in videos) {
        val srcFile = File(video.filePath)
        if (!srcFile.exists()) continue
        val ext = srcFile.extension.lowercase(Locale.US).ifBlank { "mp4" }
        val mime = when (ext) {
          "webm" -> "video/webm"
          "3gp" -> "video/3gpp"
          "mov" -> "video/quicktime"
          else -> "video/mp4"
        }
        val safeTitle = video.title.replace(Regex("[^A-Za-z0-9_\\- ]"), "_").trim().ifBlank { "vastu_video" }
        val fileName = "${safeTitle}_${video.id.take(6)}.$ext"

        val ok = runCatching {
          if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val values = android.content.ContentValues().apply {
              put(android.provider.MediaStore.Downloads.DISPLAY_NAME, fileName)
              put(android.provider.MediaStore.Downloads.MIME_TYPE, mime)
              put(
                android.provider.MediaStore.Downloads.RELATIVE_PATH,
                "${android.os.Environment.DIRECTORY_DOWNLOADS}/Astrolabe_Vastu_Videos",
              )
              put(android.provider.MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
              ?: return@runCatching false
            resolver.openOutputStream(uri)?.use { out ->
              srcFile.inputStream().use { input -> input.copyTo(out) }
            } ?: return@runCatching false
            values.clear()
            values.put(android.provider.MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
          } else {
            val downloadsDir = File(
              context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS),
              "Astrolabe_Vastu_Videos",
            ).apply { mkdirs() }
            srcFile.copyTo(File(downloadsDir, fileName), overwrite = true)
            true
          }
        }.getOrDefault(false)
        if (ok) savedCount++
      }
      return savedCount
    }

    fun shareMultipleVideos(context: Context, videos: List<VastuWorkVideo>): Boolean {
      val authority = "${context.packageName}.fileprovider"
      val uris = ArrayList<Uri>()
      for (video in videos) {
        val file = File(video.filePath)
        if (!file.exists()) continue
        runCatching {
          uris.add(androidx.core.content.FileProvider.getUriForFile(context, authority, file))
        }
      }
      if (uris.isEmpty()) return false
      val intent = if (uris.size == 1) {
        android.content.Intent(android.content.Intent.ACTION_SEND).apply {
          type = "video/*"
          putExtra(android.content.Intent.EXTRA_STREAM, uris.first())
          addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      } else {
        android.content.Intent(android.content.Intent.ACTION_SEND_MULTIPLE).apply {
          type = "video/*"
          putParcelableArrayListExtra(android.content.Intent.EXTRA_STREAM, uris)
          addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      }
      return runCatching {
        context.startActivity(
          android.content.Intent.createChooser(intent, "Share / Save ${uris.size} Vastu Video(s)"),
        )
        true
      }.getOrDefault(false)
    }
  }
}
