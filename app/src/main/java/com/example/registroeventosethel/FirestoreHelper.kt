package com.jhonboop.eventosethel

import android.content.Context
import android.util.Log
import com.example.registroeventosethel.AppContext
import com.example.registroeventosethel.FirestoreServicios
import com.example.registroeventosethel.Servicio
import com.example.registroeventosethel.firebase.FirestoreProveedores
import com.google.firebase.firestore.FirebaseFirestore

object FirestoreHelper {
    val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }

    val firestoreServicios = FirestoreServicios()

    val firestoreProveedores: FirestoreProveedores by lazy {
        FirestoreProveedores(AppContext.appContext)
    }

    fun agregarServicioFS(servicio: Servicio) {
        val data = hashMapOf(
            "idProveedor" to servicio.idProveedor,
            "codigo" to servicio.codigo,
            "nombre" to servicio.nombre,
            "tipo" to servicio.tipo,
            "costo" to servicio.costo
        )

        db.collection("servicios")
            .document(servicio.id.toString())
            .set(data)
    }

    fun eliminarServicioFS(idServicio: Long) {
        db.collection("servicios")
            .document(idServicio.toString())
            .delete()
    }

    fun actualizarServicioFS(servicio: Servicio) {
        val data = hashMapOf(
            "idProveedor" to servicio.idProveedor,
            "codigo" to servicio.codigo,
            "nombre" to servicio.nombre,
            "tipo" to servicio.tipo,
            "costo" to servicio.costo
        )

        db.collection("servicios")
            .document(servicio.id.toString())
            .update(data as Map<String, Any>)
            .addOnSuccessListener {
                Log.d("SYNC", "Servicio actualizado en Firestore")
            }
            .addOnFailureListener { e ->
                Log.e("SYNC", "Error al actualizar servicio en Firestore", e)
            }
    }

    // Instancia global de FirestoreProveedores
    lateinit var proveedores: FirestoreProveedores

    fun init(context: Context) {
        proveedores = FirestoreProveedores(context)
    }

}

