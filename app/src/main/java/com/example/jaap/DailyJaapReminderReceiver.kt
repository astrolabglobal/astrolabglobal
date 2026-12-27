package com.example.jaap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Receives scheduled daily 9:00 AM and 7:00 PM repeating alarms and posts
 * the Jaap deep-link notification that opens directly into the Jaap section.
 */
class DailyJaapReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val slot = JaapSlot.fromNameOrNull(intent.getStringExtra(JaapReminderHelper.EXTRA_JAAP_SLOT))
      ?: JaapSlot.MORNING_9AM
    JaapReminderHelper.postDailyJaapNotification(context, slot)
  }
}
