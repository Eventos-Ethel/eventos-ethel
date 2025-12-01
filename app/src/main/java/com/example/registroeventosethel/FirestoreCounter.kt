package com.example.registroeventosethel.firebase

import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log

object FirestoreCounter {

    private val db = FirebaseFirestore.getInstance()

    fun inicializarContadorServicios() {
        val ref = db.collection("counters").document("services")
        ref.get().addOnSuccessListener { snap ->
            if (!snap.exists()) {
                ref.set(mapOf("last" to 0))
            }
        }.addOnFailureListener {
            Log.w("SYNC", "No se pudo inicializar counter services", it)
        }
    }
    fun obtenerSiguienteCodigoServicio(onResult: (String) -> Unit) {
        val ref = db.collection("counters").document("services")

        db.runTransaction { tx ->
            val data = tx.get(ref)
            val last = data.getLong("last") ?: 0L
            val next = last + 1
            tx.update(ref, "last", next)
            return@runTransaction "SERV" + String.format("%03d", next)
        }.addOnSuccessListener { codigo ->
            onResult(codigo)
        }.addOnFailureListener { e ->
            e.printStackTrace()
            onResult("SERVERR")
        }
    }

    fun recalcularContadorServicios() {
        db.collectionGroup("servicios")
            .get()
            .addOnSuccessListener { snapshot ->
                val cantidad = snapshot.size()
                db.collection("counters").document("services")
                    .set(mapOf("last" to cantidad))
                    .addOnSuccessListener { Log.d("SYNC", "Contador recalculado a $cantidad") }
                    .addOnFailureListener { Log.e("SYNC", "Error actualizando contador", it) }
            }
            .addOnFailureListener { Log.e("SYNC", "Error obteniendo servicios para recalcular contador", it) }
    }
}
