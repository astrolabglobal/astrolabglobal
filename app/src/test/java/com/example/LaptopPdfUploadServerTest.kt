package com.example

import com.example.network.LaptopPdfUploadServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.StandardCharsets

class LaptopPdfUploadServerTest {

  @Test
  fun extractsBoundaryFromMultipartHeader() {
    assertEquals(
      "----WebKitFormBoundaryABC123",
      LaptopPdfUploadServer.extractBoundary(
        "multipart/form-data; boundary=----WebKitFormBoundaryABC123",
      ),
    )
    assertEquals(
      "xyz789",
      LaptopPdfUploadServer.extractBoundary(
        "multipart/form-data; boundary=\"xyz789\"",
      ),
    )
  }

  @Test
  fun parsesPinAndPdfBinaryFromMultipartBody() {
    val boundary = "----TestBoundary"
    val fakePdf = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\n".toByteArray(StandardCharsets.ISO_8859_1)
    val raw = buildString {
      append("--$boundary\r\n")
      append("Content-Disposition: form-data; name=\"pin\"\r\n\r\n")
      append("123456\r\n")
      append("--$boundary\r\n")
      append("Content-Disposition: form-data; name=\"pdf\"; filename=\"gpay_statement_2025.01_2025.02.pdf\"\r\n")
      append("Content-Type: application/pdf\r\n\r\n")
      append(String(fakePdf, StandardCharsets.ISO_8859_1))
      append("\r\n--$boundary--\r\n")
    }.toByteArray(StandardCharsets.ISO_8859_1)

    val parts = LaptopPdfUploadServer.parseMultipartParts(raw, boundary)
    assertEquals(2, parts.size)

    val pinPart = parts.firstOrNull { it.name == "pin" }
    assertNotNull(pinPart)
    assertEquals("123456", pinPart!!.data.toString(StandardCharsets.UTF_8))

    val pdfPart = parts.firstOrNull { it.name == "pdf" }
    assertNotNull(pdfPart)
    assertEquals("gpay_statement_2025.01_2025.02.pdf", pdfPart!!.fileName)
    assertTrue(LaptopPdfUploadServer.isPdfBytes(pdfPart.data))
  }

  @Test
  fun rejectsNonPdfAndSanitizesTraversalFileNames() {
    assertFalse(LaptopPdfUploadServer.isPdfBytes("hello world".toByteArray()))
    assertEquals(
      "gpay_statement_1.pdf",
      LaptopPdfUploadServer.sanitizePdfFileName("../../folder/gpay_statement_1.pdf"),
    )
    assertEquals(
      "statement.pdf",
      LaptopPdfUploadServer.sanitizePdfFileName("C:\\Users\\Me\\statement"),
    )
  }
}
