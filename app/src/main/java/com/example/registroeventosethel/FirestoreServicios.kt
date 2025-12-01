package com.example.registroeventosethel

import com.example.registroeventosethel.Servicio
import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log

class FirestoreServicios {

    private val db = FirebaseFirestore.getInstance()

    fun guardarServicio(proveedorFsId: String, servicio: Servicio) {
        // --- CAMBIO CLAVE: Usamos el CODIGO como ID del documento ---
        // Esto evita que el ID 1 del Celular A sobrescriba al ID 1 del Celular B
        val docRef = db.collection("servicios")
            .document(servicio.codigo)

        val data = hashMapOf(
            "idLocal" to servicio.id, // Guardamos el ID local solo como referencia
            "codigo" to servicio.codigo,
            "nombre" to servicio.nombre,
            "tipo" to servicio.tipo,
            "costo" to servicio.costo,
            "idProveedorLocal" to servicio.idProveedor,
            "proveedorFirestoreId" to proveedorFsId
        )

        docRef.set(data)
            .addOnSuccessListener { Log.d("SYNC", "Servicio ${servicio.codigo} subido correctamente") }
            .addOnFailureListener { e -> Log.e("SYNC", "Error subiendo servicio", e) }
    }

    fun eliminarServicio(codigoServicio: String) {
        // Borramos usando el código
        db.collection("servicios")
            .document(codigoServicio)
            .delete()
            .addOnSuccessListener { Log.d("SYNC", "Servicio $codigoServicio eliminado") }
            .addOnFailureListener { e -> Log.e("SYNC", "Error al eliminar servicio", e) }
    }

    // Sobrecarga por si pasas el ID numérico (opcional, pero ayuda a evitar errores de compilación viejos)
    fun eliminarServicio(idServicio: Long) {
        Log.w("SYNC", "Intento de borrar por ID numérico obsoleto. Usa el código.")
    }
}