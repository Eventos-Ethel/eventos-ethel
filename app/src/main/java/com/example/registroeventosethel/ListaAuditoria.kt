package com.example.registroeventosethel

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import java.text.SimpleDateFormat
import java.util.Locale

class ListaAuditoria : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_auditoria)
        val titulo = findViewById<TextView>(R.id.tvTituloAuditoria)
        val lista = findViewById<ListView>(R.id.listViewAuditoria)
        findViewById<Button>(R.id.btnRegresarAuditoria).setOnClickListener { finish() }
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: run { finish(); return }
        titulo.text = "Cargando historial…"
        FirebaseFirestore.getInstance().collection("auditoria_v2")
            .orderBy("fecha", Query.Direction.DESCENDING).limit(100).get(Source.SERVER)
            .addOnSuccessListener { snap ->
                if (isFinishing || isDestroyed || FirebaseAuth.getInstance().currentUser?.uid != uid) return@addOnSuccessListener
                val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                titulo.text = if (snap.isEmpty) "Sin actividad nueva" else "Historial · ${snap.size()} registros"
                lista.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, snap.documents.map { d ->
                    val fecha = d.getTimestamp("fecha")?.toDate()?.let { fmt.format(it) } ?: ""
                    val entidad = if (d.getString("entidad") == "eventos_v2") "Evento" else "Proveedor y servicio"
                    "$fecha · ${d.getString("accion")} $entidad\nUsuario: ${d.getString("uid")}\nRegistro: ${d.getString("documento")}"
                })
            }.addOnFailureListener { if (!isFinishing && !isDestroyed) titulo.text = "Acceso denegado o sin conexión" }
    }
}
