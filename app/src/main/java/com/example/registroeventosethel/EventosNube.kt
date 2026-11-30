package com.example.registroeventosethel

import android.app.AlertDialog
import android.content.Intent
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.GridView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

// Coleccion nueva; los eventos anteriores de SQLite y Firestore no se migran.
object EventosNube {
    private val auth get() = FirebaseAuth.getInstance()
    private val eventos get() = FirebaseFirestore.getInstance().collection("eventos_v2")
    private data class Fila(val id: String, val evento: Evento, val servicios: String)
    private fun vigente(a: AppCompatActivity) = !a.isFinishing && !a.isDestroyed
    private fun aviso(a: AppCompatActivity, mensaje: String) {
        if (vigente(a)) Toast.makeText(a, mensaje, Toast.LENGTH_LONG).show()
    }
    private fun campos(e: Evento): Map<String, Any> = mapOf(
        "nombreCliente" to e.nombreCliente.trim(), "dni" to e.dni.trim(),
        "celular" to e.celular.trim(), "descripcion" to e.descripcion.trim(),
        "fecha" to e.fecha.trim(), "hora" to e.hora.trim(),
        "tipo" to e.tipo.trim(), "invitados" to e.invitados,
        "ubicacion" to e.ubicacion.trim()
    )
    private fun valido(e: Evento): Boolean = e.nombreCliente.isNotBlank() &&
        e.nombreCliente.trim().length <= 150 && e.dni.trim().length <= 30 &&
        e.celular.trim().length <= 30 && e.descripcion.trim().length <= 2000 &&
        e.fecha.isNotBlank() && e.fecha.trim().length <= 30 &&
        e.hora.isNotBlank() && e.hora.trim().length <= 30 &&
        e.tipo.isNotBlank() && e.tipo.trim().length <= 100 &&
        e.ubicacion.trim().length <= 300 && e.invitados in 0..1000000 &&
        e.precio.isFinite() && e.precio in 0.0..100000000.0

    fun registrar(a: AppCompatActivity, intent: Intent, servicios: List<Servicio>,
                  total: Double, boton: Button, exito: () -> Unit) {
        val uid = auth.currentUser?.uid ?: run { aviso(a, "Inicia sesion primero"); return }
        val e = Evento(nombreCliente = intent.getStringExtra("nombre") ?: "",
            dni = intent.getStringExtra("dni") ?: "", celular = intent.getStringExtra("celular") ?: "",
            descripcion = intent.getStringExtra("descripcion") ?: "", fecha = intent.getStringExtra("fecha") ?: "",
            hora = intent.getStringExtra("hora") ?: "", tipo = intent.getStringExtra("tipo") ?: "",
            invitados = intent.getIntExtra("invitados", 0), ubicacion = intent.getStringExtra("ubicacion") ?: "",
            precio = total)
        val resumen = servicios.joinToString("; ") { "${it.nombre} (S/ ${it.costo})" }
        if (!valido(e) || resumen.length > 4000) { aviso(a, "Revisa los datos del evento"); return }
        val datos = campos(e) + mapOf("uid" to uid, "precio" to e.precio,
            "serviciosResumen" to resumen, "creadoEn" to FieldValue.serverTimestamp(),
            "actualizadoEn" to FieldValue.serverTimestamp())
        boton.isEnabled = false
        aviso(a, "Esperando confirmacion de Firestore...")
        HistorialNube.crear(eventos.document(), datos).addOnSuccessListener {
            if (vigente(a) && auth.currentUser?.uid == uid) {
                aviso(a, "Evento guardado en la nube")
                exito()
            }
        }.addOnFailureListener {
            if (vigente(a)) { boton.isEnabled = true; aviso(a, "No se pudo guardar en la nube") }
        }
    }

    fun mostrarLista(a: AppCompatActivity, admin: Boolean) {
        if (!vigente(a)) return
        a.setContentView(R.layout.activity_lista_eventos)
        val titulo = a.findViewById<TextView>(R.id.txvListaEventPP)
        titulo.text = "Cargando eventos en nube..."
        val grid = a.findViewById<GridView>(R.id.gridViewEventos)
        a.findViewById<Button>(R.id.btnRegresarLE).setOnClickListener { a.finish() }
        val uid = auth.currentUser?.uid ?: run { aviso(a, "Inicia sesion primero"); a.finish(); return }
        // La regla de servidor determina si el usuario es admin; no basta esta variable de interfaz.
        val consulta = if (admin) eventos else eventos.whereEqualTo("uid", uid)
        consulta.get(Source.SERVER).addOnSuccessListener { snap ->
            if (!vigente(a) || auth.currentUser?.uid != uid || a.findViewById<GridView>(R.id.gridViewEventos) !== grid) return@addOnSuccessListener
            val filas = snap.documents.sortedByDescending { it.getTimestamp("creadoEn")?.seconds ?: 0L }.mapNotNull { doc ->
                val e = Evento(nombreCliente = doc.getString("nombreCliente") ?: "",
                    dni = doc.getString("dni") ?: "", celular = doc.getString("celular") ?: "",
                    descripcion = doc.getString("descripcion") ?: "", fecha = doc.getString("fecha") ?: "",
                    hora = doc.getString("hora") ?: "", tipo = doc.getString("tipo") ?: "",
                    invitados = doc.getLong("invitados")?.toInt() ?: 0,
                    ubicacion = doc.getString("ubicacion") ?: "", precio = doc.getDouble("precio") ?: 0.0)
                Fila(doc.id, e, doc.getString("serviciosResumen") ?: "")
            }
            titulo.text = "Eventos en nube (${filas.size})"
            grid.adapter = ArrayAdapter(a, android.R.layout.simple_list_item_1, filas.map { f ->
                "${f.evento.nombreCliente} - ${f.evento.fecha} ${f.evento.hora}\nS/ ${f.evento.precio} | ${f.evento.invitados} invitados" +
                    if (f.servicios.isNotBlank()) "\n${f.servicios}" else ""
            })
            grid.setOnItemClickListener { _, _, pos, _ ->
                val f = filas[pos]
                val destino = if (admin) EditarEventoAdmin::class.java else EditarEvento::class.java
                a.startActivity(Intent(a, destino).putExtra("evento", f.evento).putExtra("nubeId", f.id))
            }
            grid.setOnItemLongClickListener { _, _, pos, _ ->
                val f = filas[pos]
                AlertDialog.Builder(a).setTitle("Eliminar evento de la nube")
                    .setMessage("Se eliminara ${f.evento.nombreCliente} de Firestore. Continuar?")
                    .setNegativeButton("Cancelar", null).setPositiveButton("Eliminar") { _, _ ->
                        HistorialNube.eliminar(eventos.document(f.id)).addOnSuccessListener {
                            if (vigente(a) && auth.currentUser?.uid == uid) {
                                aviso(a, "Evento eliminado de la nube")
                                mostrarLista(a, admin)
                            }
                        }.addOnFailureListener { aviso(a, "No se pudo eliminar el evento") }
                    }.show()
                true
            }
        }.addOnFailureListener {
            if (vigente(a) && a.findViewById<GridView>(R.id.gridViewEventos) === grid) {
                titulo.text = "No se pudo cargar la nube"
                aviso(a, "Revisa la conexion y los permisos")
            }
        }
    }

    fun actualizar(a: AppCompatActivity, id: String, e: Evento, boton: Button) {
        val uid = auth.currentUser?.uid ?: run { aviso(a, "Inicia sesion primero"); return }
        if (!valido(e)) { aviso(a, "Revisa los datos del evento"); return }
        boton.isEnabled = false
        HistorialNube.editar(eventos.document(id), campos(e) + ("actualizadoEn" to FieldValue.serverTimestamp()))
            .addOnSuccessListener {
                if (vigente(a) && auth.currentUser?.uid == uid) { aviso(a, "Evento actualizado en la nube"); a.finish() }
            }.addOnFailureListener {
                if (vigente(a)) { boton.isEnabled = true; aviso(a, "No se pudo actualizar el evento") }
            }
    }
}
