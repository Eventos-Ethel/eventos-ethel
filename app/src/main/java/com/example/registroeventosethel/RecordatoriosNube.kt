package com.example.registroeventosethel

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object RecordatoriosNube {
    fun revisar(a: AppCompatActivity, admin: Boolean) {
        val anterior = PendingIntent.getBroadcast(a, 0, Intent(a, RevisorEventosReceiver::class.java), PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if (anterior != null) { (a.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(anterior); anterior.cancel() }
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        NotificacionUtils.crearCanal(a)
        val col = FirebaseFirestore.getInstance().collection("eventos_v2")
        val consulta = if (admin) col else col.whereEqualTo("uid", uid)
        consulta.get(Source.SERVER).addOnSuccessListener { snap ->
            if (a.isFinishing || a.isDestroyed || FirebaseAuth.getInstance().currentUser?.uid != uid || !a.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) return@addOnSuccessListener
            val hoy = LocalDate.now()
            val formato = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            val n = snap.documents.count { d ->
                val fecha = runCatching { LocalDate.parse(d.getString("fecha") ?: "", formato) }.getOrNull()
                fecha == hoy || fecha == hoy.plusDays(1)
            }
            if (n > 0) NotificacionUtils.mostrarNotificacion(a, "Recordatorio de eventos", "Tienes $n evento(s) para hoy o mañana")
            else (a.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager).cancel(1001)
        }
    }
    fun cancelar(a: AppCompatActivity) {
        (a.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager).cancel(1001)
    }
}
