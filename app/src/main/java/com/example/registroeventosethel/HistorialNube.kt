package com.example.registroeventosethel

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch

object HistorialNube {
    private fun guardar(ref: DocumentReference, accion: String, cambio: (WriteBatch) -> Unit): Task<Void> {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Tasks.forException(IllegalStateException("Sin sesion"))
        val db = FirebaseFirestore.getInstance()
        val batch = db.batch()
        cambio(batch)
        batch.set(db.collection("auditoria_v2").document(), mapOf(
            "uid" to uid, "accion" to accion, "entidad" to ref.parent.id,
            "documento" to ref.id, "fecha" to FieldValue.serverTimestamp()))
        return batch.commit()
    }
    fun crear(ref: DocumentReference, datos: Map<String, Any>): Task<Void> =
        guardar(ref, "crear") { it.set(ref, datos) }
    fun editar(ref: DocumentReference, datos: Map<String, Any>): Task<Void> =
        guardar(ref, "editar") { it.update(ref, datos) }
    fun eliminar(ref: DocumentReference): Task<Void> =
        guardar(ref, "eliminar") { it.delete(ref) }
}
