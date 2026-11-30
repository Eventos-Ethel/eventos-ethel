package com.example.registroeventosethel

import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

object CalendarioNube {
    private val formato = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)
    fun fecha(texto: String): LocalDate? = runCatching { LocalDate.parse(texto.trim(), formato) }.getOrNull()

    fun cargar(a: AppCompatActivity, admin: Boolean, exito: (List<Evento>) -> Unit, fallo: () -> Unit) {
        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid ?: run { fallo(); return }
        val col = FirebaseFirestore.getInstance().collection("eventos_v2")
        val query = if (admin) col else col.whereEqualTo("uid", uid)
        query.get(Source.SERVER).addOnSuccessListener { snap ->
            if (!a.isFinishing && !a.isDestroyed && auth.currentUser?.uid == uid) {
                exito(snap.documents.map { doc ->
                    Evento(nombreCliente = doc.getString("nombreCliente") ?: "",
                        dni = doc.getString("dni") ?: "", celular = doc.getString("celular") ?: "",
                        descripcion = doc.getString("descripcion") ?: "", fecha = doc.getString("fecha") ?: "",
                        hora = doc.getString("hora") ?: "", tipo = doc.getString("tipo") ?: "",
                        invitados = doc.getLong("invitados")?.toInt() ?: 0,
                        ubicacion = doc.getString("ubicacion") ?: "", precio = doc.getDouble("precio") ?: 0.0)
                })
            }
        }.addOnFailureListener {
            if (!a.isFinishing && !a.isDestroyed && auth.currentUser?.uid == uid) fallo()
        }
    }
}