package com.example.registroeventosethel

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class RevisorEventosReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Legacy SQLite reminder disabled; foreground reminders now use Firestore.
    }
}
