package com.supernova.launcher.tasker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TaskerSlotReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_UPDATE_SLOT) return
        val slot = intent.getStringExtra("slot")?.removePrefix("%")?.trim()
        if (slot.isNullOrEmpty()) return

        // Passing an empty string "" explicitly clears that field; omitting the extra preserves existing value
        fun extraOrNull(key: String): String? =
            if (intent.hasExtra(key)) intent.getStringExtra(key).orEmpty() else null

        TaskerSlotStore.update(
            context = context,
            slotKey = slot,
            label = extraOrNull("label"),
            icon = extraOrNull("icon"),
            tap = extraOrNull("tap"),
            swipeUp = extraOrNull("swipe_up"),
            swipeDown = extraOrNull("swipe_down"),
            clear = intent.getBooleanExtra("clear", false)
        )
    }

    companion object {
        const val ACTION_UPDATE_SLOT = "com.supernova.launcher.UPDATE_SLOT"
    }
}