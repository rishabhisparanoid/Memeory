package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MemeoryNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (!WittyNotificationManager.isRemindersEnabled(context)) return
        val tabIndex = intent?.getIntExtra(WittyNotificationManager.EXTRA_TARGET_TAB, -1)
            ?.takeIf { it in 0..3 }
        WittyNotificationManager.showWittyNotification(
            context = context,
            liveHeadline = WittyNotificationManager.getSavedHeadline(context),
            preferredTabIndex = tabIndex
        )
    }
}
