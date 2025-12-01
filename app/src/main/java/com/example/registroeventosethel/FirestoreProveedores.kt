package com.example.registroeventosethel.firebase

import android.content.Context
import android.util.Log
import com.example.registroeventosethel.Proveedor
import com.example.registroeventosethel.SqliteHelper
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class FirestoreProveedores(private val context: Context) {

    private val db = FirebaseFirestore.getInstance()
    private val localDB = SqliteHelper(context)

    // 🔥 SUBIR LOCAL ➜ FIRESTORE
    fun subirProveedor(proveedor: Proveedor) {

        // Si NO tiene firestoreId, crear documento nuevo
        val docRef = if (proveedor.firestoreId.isEmpty()) {
            db.collection("proveedores").document() // genera ID
        } else {
            db.collection("proveedores").document(proveedor.firestoreId)
        }

        proveedor.firestoreId = docRef.id

        val data = hashMapOf(
            "id" to proveedor.id,                // 👈 IMPORTANTE!
            "codigo" to proveedor.codigo,
            "tipo" to proveedor.tipo,
            "nombre" to proveedor.nombre,
            "direccion" to proveedor.direccion,
            "provincia" to proveedor.provincia,
            "distrito" to proveedor.distrito,
            "telefono" to proveedor.telefono,
            "correo" to proveedor.correo,
            "precio" to proveedor.precio,
            "firestoreId" to proveedor.firestoreId
        )

        docRef.set(proveedor, SetOptions.merge())
            .addOnSuccessListener { Log.d("SYNC", "Proveedor subido a Firestore (${docRef.id})") }
            .addOnFailureListener { Log.e("SYNC", "Error al subir proveedor", it) }
    }

    // 🔥 ESCUCHAR FIRESTORE ➜ GUARDAR LOCAL
    fun escucharCambios() {
        db.collection("proveedores")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    Log.e("SYNC", "Error escuchando Firestore", error)
                    return@addSnapshotListener
                }

                for (doc in snapshot.documents) {
                    val proveedor = doc.toObject(Proveedor::class.java)
                    if (proveedor != null) {
                        proveedor.firestoreId = doc.id
                        // No forzamos id numérico desde Firestore.
                        localDB.insertarOActualizarProveedor(proveedor)
                    }
                }
            }
    }

    // 🔥 ELIMINAR EN FIRESTORE
    fun eliminarProveedor(proveedor: Proveedor) {
        if (proveedor.firestoreId.isBlank()) {
            Log.e("SYNC", "ERROR: proveedor sin firestoreId")
            return
        }

        db.collection("proveedores")
            .document(proveedor.firestoreId)
            .delete()
            .addOnSuccessListener { Log.d("SYNC", "Proveedor eliminado en Firestore") }
            .addOnFailureListener { Log.e("SYNC", "Error al eliminar proveedor", it) }
    }

    fun actualizarProveedor(proveedor: Proveedor) {
        val idFirestore = proveedor.firestoreId
        if (idFirestore.isNullOrEmpty()) return

        db.collection("proveedores")
            .document(idFirestore)
            .set(proveedor)
            .addOnSuccessListener { Log.d("SYNC", "Proveedor actualizado en Firestore") }
            .addOnFailureListener { Log.e("SYNC", "Error al actualizar proveedor", it) }
    }


}
