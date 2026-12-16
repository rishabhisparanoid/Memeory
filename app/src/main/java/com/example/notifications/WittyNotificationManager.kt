package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

data class WittyPing(
    val title: String,
    val body: String,
    val targetTabIndex: Int,
)

object WittyNotificationManager {

    const val CHANNEL_ID = "memeory_daily_pulse"
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val EXTRA_TARGET_TAB = "receiver_target_tab"

    private const val PREFS_NAME = "memeory_notif_prefs"
    private const val KEY_REMINDERS_ENABLED = "reminders_enabled"
    private const val KEY_LATEST_HEADLINE = "latest_headline"
    private const val KEY_ROTATION_INDEX = "rotation_index"

    private const val MORNING_REQ_CODE = 4101
    private const val EVENING_REQ_CODE = 4102

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Memeory Study Pings",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Witty daily UPSC news alerts, PYQ challenges, and streak reminders."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isRemindersEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_REMINDERS_ENABLED, true) && hasNotificationPermission(context)
    }

    fun setRemindersEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_REMINDERS_ENABLED, enabled)
            .apply()
        scheduleDailyWittyReminders(context, enabled)
    }

    fun saveLatestHeadline(context: Context, headline: String?) {
        if (headline.isNullOrBlank()) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LATEST_HEADLINE, headline.take(120))
            .apply()
    }

    fun getSavedHeadline(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LATEST_HEADLINE, null)
    }

    fun showWittyNotification(
        context: Context,
        liveHeadline: String? = getSavedHeadline(context),
        preferredTabIndex: Int? = null,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val idx = prefs.getInt(KEY_ROTATION_INDEX, 0)
        prefs.edit().putInt(KEY_ROTATION_INDEX, (idx + 1) % 1000).apply()

        val ping = pickWittyPing(idx, liveHeadline, preferredTabIndex)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, ping.targetTabIndex)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            ping.targetTabIndex + 800,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(ping.title)
            .setContentText(ping.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(ping.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        return try {
            val notifId = 7200 + (idx % 50)
            NotificationManagerCompat.from(context).notify(notifId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun scheduleDailyWittyReminders(context: Context, enabled: Boolean) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val morningPi = PendingIntent.getBroadcast(
            context,
            MORNING_REQ_CODE,
            Intent(context, MemeoryNotificationReceiver::class.java).apply {
                putExtra(EXTRA_TARGET_TAB, 0)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val eveningPi = PendingIntent.getBroadcast(
            context,
            EVENING_REQ_CODE,
            Intent(context, MemeoryNotificationReceiver::class.java).apply {
                putExtra(EXTRA_TARGET_TAB, 1)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled || !hasNotificationPermission(context)) {
            alarmManager.cancel(morningPi)
            alarmManager.cancel(eveningPi)
            return
        }

        val morningCal = nextTriggerCalendar(hourOfDay = 8, minute = 30)
        val eveningCal = nextTriggerCalendar(hourOfDay = 20, minute = 0)

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            morningCal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            morningPi
        )
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            eveningCal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            eveningPi
        )
    }

    private fun nextTriggerCalendar(hourOfDay: Int, minute: Int): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
    }

    private fun pickWittyPing(
        idx: Int,
        liveHeadline: String?,
        preferredTabIndex: Int?,
    ): WittyPing {
        val trimmedHeadline = liveHeadline?.trim()?.take(85)?.takeIf { it.isNotBlank() }
        val bank = buildList {
            if (trimmedHeadline != null) {
                add(
                    WittyPing(
                        title = "Breaking UPSC Wire + Meme Drop 🔥",
                        body = "\"$trimmedHeadline\" — 2 mins on Memeory and you're ahead of 90% of Prelims Twitter.",
                        targetTabIndex = 0
                    )
                )
            }
            add(
                WittyPing(
                    title = "Laxmikanth is judging you rn 👀",
                    body = "Your study streak is side-eyeing that 45-min Reels scroll. Claim 1 daily brief & protect your XP!",
                    targetTabIndex = 0
                )
            )
            add(
                WittyPing(
                    title = "Prelims PYQ check: Don't guess Option A 😅",
                    body = "We shuffled today's UPSC PYQ & current affairs options. Come prove your accuracy!",
                    targetTabIndex = 1
                )
            )
            add(
                WittyPing(
                    title = "Nothing ever happens? Today's feed says otherwise 👀",
                    body = "Fresh Easy, Intermediate & Hard GS briefs just dropped on your feed.",
                    targetTabIndex = 0
                )
            )
            add(
                WittyPing(
                    title = "Spin the Globe, lock in Hard IR 🌍",
                    body = "Fresh India bilateral headlines just landed on the 3D globe. Tap a pin for +15 XP.",
                    targetTabIndex = 2
                )
            )
            add(
                WittyPing(
                    title = "Absolute Cinema: Your study timer is watching 🎬",
                    body = "Real minutes only—no fake stat edits here. Log 3 genuine minutes & climb the leaderboard!",
                    targetTabIndex = 1
                )
            )
            add(
                WittyPing(
                    title = "Somebody get these distractions out of here 👑",
                    body = "Article 39(b), Pigeon Doctor One Health & today's live wire just hit the feed. Tap in!",
                    targetTabIndex = 0
                )
            )
            add(
                WittyPing(
                    title = "An IQ Too High? Prove it on Prelims 🧠",
                    body = "2-minute Easy, Intermediate & Hard GS quiz waiting. Don't let folk 😭😭😭😭 catch your streak slipping.",
                    targetTabIndex = 1
                )
            )
        }
        val chosen = bank[idx % bank.size]
        return if (preferredTabIndex != null) chosen.copy(targetTabIndex = preferredTabIndex) else chosen
    }
}
