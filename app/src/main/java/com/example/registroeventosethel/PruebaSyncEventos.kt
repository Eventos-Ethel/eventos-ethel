package com.example.registroeventosethel

import android.content.Context
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

// Diagnostico temporal: no transmite nombres, DNI, telefonos ni otros datos de clientes.
object PruebaSyncEventos {
    fun enviar(context: Context, tipo: String, invitados: Int) {
        val ctx = context.applicationContext
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val ref = FirebaseFirestore.getInstance().collection("pruebas_sync_eventos").document()
        val datos = mapOf(
            "uid" to uid,
            "tipo" to tipo.take(100),
            "invitados" to invitados,
            "creadoEn" to FieldValue.serverTimestamp()
        )
        ref.set(datos)
            .addOnSuccessListener {
                Toast.makeText(ctx, "Prueba de nube confirmada", Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener {
                Toast.makeText(ctx, "Prueba de nube rechazada; evento local conservado", Toast.LENGTH_LONG).show()
            }
    }
}