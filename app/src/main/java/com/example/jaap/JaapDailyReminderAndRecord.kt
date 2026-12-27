package com.example.jaap

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.astrology.ClientDurationStatusHelper
import com.example.astrology.GroupPromoterEngine
import com.example.data.WaitingListEntity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class JaapSlot(
  val labelEn: String,
  val labelHi: String,
  val hour24: Int,
  val minute: Int,
  val alarmRequestCode: Int,
  val deepLink: String,
) {
  MORNING_9AM(
    labelEn = "9:00 AM Morning",
    labelHi = "सुबह 9:00 बजे",
    hour24 = 9,
    minute = 0,
    alarmRequestCode = 9001,
    deepLink = "astrolabe://jaap?slot=MORNING_9AM",
  ),
  EVENING_7PM(
    labelEn = "7:00 PM Evening",
    labelHi = "शाम 7:00 बजे",
    hour24 = 19,
    minute = 0,
    alarmRequestCode = 19001,
    deepLink = "astrolabe://jaap?slot=EVENING_7PM",
  ),
  SELF_PRACTICE(
    labelEn = "Self Practice",
    labelHi = "स्व-अभ्यास",
    hour24 = -1,
    minute = -1,
    alarmRequestCode = 0,
    deepLink = "astrolabe://jaap?slot=SELF_PRACTICE",
  ),
  ;

  companion object {
    fun fromNameOrNull(value: String?): JaapSlot? =
      entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) }

    fun autoForHour(hourOfDay: Int): JaapSlot = when (hourOfDay) {
      in 5..13 -> MORNING_9AM
      in 16..23 -> EVENING_7PM
      else -> SELF_PRACTICE
    }
  }
}

data class JaapSessionRecord(
  val id: String,
  val clientEmail: String,
  val clientName: String,
  val groupId: String,
  val dateIso: String,
  val timestampMillis: Long,
  val slot: JaapSlot,
  val religionName: String,
  val sessionTitle: String,
  val chantCount: Int,
  val durationSeconds: Int,
  val completed: Boolean,
  val notes: String = "",
) {
  fun formattedDateTime(): String {
    val fmt = SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.getDefault())
    return fmt.format(Date(timestampMillis))
  }

  fun formattedDuration(): String {
    val m = durationSeconds / 60
    val s = durationSeconds % 60
    return if (m > 0) "${m}m ${s}s" else "${s}s"
  }

  companion object {
    fun encodeList(records: List<JaapSessionRecord>): String {
      val arr = JSONArray()
      records.forEach { rec ->
        val obj = JSONObject()
          .put("id", rec.id)
          .put("clientEmail", rec.clientEmail)
          .put("clientName", rec.clientName)
          .put("groupId", rec.groupId)
          .put("dateIso", rec.dateIso)
          .put("timestampMillis", rec.timestampMillis)
          .put("slot", rec.slot.name)
          .put("religionName", rec.religionName)
          .put("sessionTitle", rec.sessionTitle)
          .put("chantCount", rec.chantCount)
          .put("durationSeconds", rec.durationSeconds)
          .put("completed", rec.completed)
          .put("notes", rec.notes)
        arr.put(obj)
      }
      return arr.toString()
    }

    fun decodeList(json: String): List<JaapSessionRecord> {
      if (json.isBlank()) return emptyList()
      return runCatching {
        val arr = JSONArray(json)
        buildList {
          for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val slot = JaapSlot.fromNameOrNull(obj.optString("slot")) ?: JaapSlot.SELF_PRACTICE
            add(
              JaapSessionRecord(
                id = obj.optString("id").ifBlank { "jaap_${obj.optLong("timestampMillis")}_$i" },
                clientEmail = obj.optString("clientEmail"),
                clientName = obj.optString("clientName"),
                groupId = obj.optString("groupId"),
                dateIso = obj.optString("dateIso"),
                timestampMillis = obj.optLong("timestampMillis", 0L),
                slot = slot,
                religionName = obj.optString("religionName"),
                sessionTitle = obj.optString("sessionTitle"),
                chantCount = obj.optInt("chantCount", 0),
                durationSeconds = obj.optInt("durationSeconds", 0),
                completed = obj.optBoolean("completed", true),
                notes = obj.optString("notes"),
              ),
            )
          }
        }.sortedByDescending { it.timestampMillis }
      }.getOrDefault(emptyList())
    }

    fun todayIso(nowMillis: Long = System.currentTimeMillis()): String {
      val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
      return fmt.format(Date(nowMillis))
    }
  }
}

object JaapReminderHelper {
  const val CHANNEL_ID = "astrolabe_daily_jaap_reminders"
  const val CHANNEL_NAME = "Daily Jaap Reminders (9 AM & 7 PM)"
  const val EXTRA_JAAP_SLOT = "extra_jaap_slot"
  const val ACTION_TRIGGER_DAILY_JAAP = "com.aistudio.astrolabe.celest.ACTION_TRIGGER_DAILY_JAAP"

  /**
   * Returns true if the client has at least one active (unexpired & non-stopped)
   * package duration under their Group ID.
   */
  fun isClientDurationActive(
    entries: List<WaitingListEntity>,
    userEmail: String,
    stoppedEntryIds: Set<String>,
    nowMillis: Long = System.currentTimeMillis(),
  ): Boolean {
    val groupId = GroupPromoterEngine.groupIdFromEmail(userEmail)
    if (groupId == GroupPromoterEngine.UNASSIGNED_GROUP_ID) return false
    return entries.any { entry ->
      GroupPromoterEngine.resolveEntryGroupId(entry).equals(groupId, ignoreCase = true) &&
        !ClientDurationStatusHelper.isEntryCompleted(entry, nowMillis) &&
        entry.id.toString() !in stoppedEntryIds
    }
  }

  /**
   * Computes the next strictly-future local epoch millis for [hour24]:[minute].
   */
  fun nextTriggerTimeMillis(
    hour24: Int,
    minute: Int,
    nowMillis: Long = System.currentTimeMillis(),
  ): Long {
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMillis
      set(Calendar.HOUR_OF_DAY, hour24)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      if (timeInMillis <= nowMillis) {
        add(Calendar.DAY_OF_YEAR, 1)
      }
    }
    return cal.timeInMillis
  }

  fun parseJaapSlotFromIntent(intent: Intent?): JaapSlot? {
    if (intent == null) return null
    intent.getStringExtra(EXTRA_JAAP_SLOT)?.let { extra ->
      JaapSlot.fromNameOrNull(extra)?.let { return it }
    }
    val data = intent.data ?: return null
    if (data.scheme.equals("astrolabe", ignoreCase = true) && data.host.equals("jaap", ignoreCase = true)) {
      return JaapSlot.fromNameOrNull(data.getQueryParameter("slot")) ?: JaapSlot.SELF_PRACTICE
    }
    return null
  }

  fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val mgr = context.getSystemService(NotificationManager::class.java) ?: return
      val existing = mgr.getNotificationChannel(CHANNEL_ID)
      if (existing == null) {
        val channel = NotificationChannel(
          CHANNEL_ID,
          CHANNEL_NAME,
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = "Daily 9:00 AM and 7:00 PM Naam Jaap links for active duration clients."
          enableVibration(true)
        }
        mgr.createNotificationChannel(channel)
      }
    }
  }

  fun scheduleDailyReminders(
    context: Context,
    enabled: Boolean,
    isClientActive: Boolean,
  ) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val slots = listOf(JaapSlot.MORNING_9AM, JaapSlot.EVENING_7PM)
    val shouldSchedule = enabled && isClientActive

    slots.forEach { slot ->
      val intent = Intent(context, DailyJaapReminderReceiver::class.java).apply {
        action = ACTION_TRIGGER_DAILY_JAAP
        putExtra(EXTRA_JAAP_SLOT, slot.name)
      }
      val pendingIntent = PendingIntent.getBroadcast(
        context,
        slot.alarmRequestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
      if (shouldSchedule) {
        val triggerAt = nextTriggerTimeMillis(slot.hour24, slot.minute)
        runCatching {
          alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            AlarmManager.INTERVAL_DAY,
            pendingIntent,
          )
        }
      } else {
        runCatching { alarmManager.cancel(pendingIntent) }
      }
    }
  }

  fun postDailyJaapNotification(context: Context, slot: JaapSlot) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) return
    }
    ensureNotificationChannel(context)

    val openIntent = Intent(context, MainActivity::class.java).apply {
      action = Intent.ACTION_VIEW
      data = Uri.parse(slot.deepLink)
      putExtra(EXTRA_JAAP_SLOT, slot.name)
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val contentIntent = PendingIntent.getActivity(
      context,
      slot.alarmRequestCode + 100,
      openIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val title = if (slot == JaapSlot.MORNING_9AM) {
      "9:00 AM Morning Jaap Link · Astrolab△E"
    } else {
      "7:00 PM Evening Jaap Link · Astrolab△E"
    }
    val body = "Tap to open your guided Naam Jaap & 108 Hand-Count session. Your full Jaap record saves automatically in the Jaap section."

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle(title)
      .setContentText(body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setAutoCancel(true)
      .setContentIntent(contentIntent)
      .build()

    runCatching {
      NotificationManagerCompat.from(context).notify(slot.alarmRequestCode, notification)
    }
  }

  fun buildJaapWhatsAppShareMessage(
    clientName: String,
    slot: JaapSlot,
  ): String = buildString {
    val greet = clientName.ifBlank { "Ji" }
    appendLine("Namaste $greet 🙏")
    appendLine()
    appendLine("Your daily *${slot.labelEn} (${slot.labelHi})* Naam Jaap link is ready in *Astrolab△E*!")
    appendLine("Tap to open your guided audio Jaap & 108 Hand-Count tutorial:")
    appendLine(slot.deepLink)
    appendLine()
    appendLine("All your chants & sessions are automatically saved inside the *Jaap Section*.")
    appendLine("ਨਾਨਕ ਦੁਖੀਆ ਸਭੁ ਸੰਸਾਰੁ ॥ ਸੋ ਸੁਖੀਆ ਜਿਸੁ ਨਾਮੁ ਅਧਾਰੁ ॥")
    append("— Dr. Bhuvnesh Gupta · Astrolab△E")
  }
}
