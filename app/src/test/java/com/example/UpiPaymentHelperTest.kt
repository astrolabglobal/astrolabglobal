package com.example

import com.example.astrology.UpiPaymentHelper
import com.example.astrology.UpiPaymentStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpiPaymentHelperTest {

  @Test
  fun validUpiIdValidation() {
    assertTrue(UpiPaymentHelper.isValidUpiId("bhuvnesh@okaxis"))
    assertTrue(UpiPaymentHelper.isValidUpiId("9855892912@okbizaxis"))
    assertFalse(UpiPaymentHelper.isValidUpiId("9855892912"))
    assertFalse(UpiPaymentHelper.isValidUpiId(""))
    assertFalse(UpiPaymentHelper.isValidUpiId("invalid@"))
  }

  @Test
  fun buildUpiUriContainsAmountAndCurrency() {
    val uri = UpiPaymentHelper.buildUpiUriString(
      upiId = "doctor@okaxis",
      payeeName = "Dr. Bhuvnesh Gupta",
      amountInr = 200,
      note = "Starter Pack",
      txnRef = "ASTRO123",
    )
    assertTrue(uri.startsWith("upi://pay?"))
    assertTrue(uri.contains("pa=doctor@okaxis"))
    assertTrue(uri.contains("am=200.00"))
    assertTrue(uri.contains("cu=INR"))
    assertTrue(uri.contains("tr=ASTRO123"))
  }

  @Test
  fun parseResponseReturnsSuccessOnlyWhenResultOkAndStatusSuccess() {
    val ok = UpiPaymentHelper.parseResponse(
      resultOk = true,
      responseExtra = "txnId=TXN998877&responseCode=00&Status=SUCCESS&ApprovalRefNo=123456",
    )
    assertEquals(UpiPaymentStatus.SUCCESS, ok.status)
    assertEquals("TXN998877", ok.referenceLabel)

    val notOk = UpiPaymentHelper.parseResponse(
      resultOk = false,
      responseExtra = "txnId=TXN998877&Status=SUCCESS",
    )
    assertEquals(UpiPaymentStatus.CANCELLED, notOk.status)
  }

  @Test
  fun parseResponseKeepsSubmittedFailureAndCancelledNonGreen() {
    assertEquals(
      UpiPaymentStatus.SUBMITTED,
      UpiPaymentHelper.parseResponse(true, "Status=SUBMITTED&txnId=T1").status,
    )
    assertEquals(
      UpiPaymentStatus.FAILURE,
      UpiPaymentHelper.parseResponse(true, "Status=FAILURE&txnId=T2").status,
    )
    assertEquals(
      UpiPaymentStatus.CANCELLED,
      UpiPaymentHelper.parseResponse(false, null).status,
    )
    assertEquals(
      UpiPaymentStatus.UNKNOWN,
      UpiPaymentHelper.parseResponse(true, "").status,
    )
  }
}
