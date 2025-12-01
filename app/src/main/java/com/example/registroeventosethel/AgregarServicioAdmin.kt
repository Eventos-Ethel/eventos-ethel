package com.example.registroeventosethel

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.registroeventosethel.firebase.FirestoreCounter

class AgregarServicioAdmin : AppCompatActivity() {

    private lateinit var dbHelper: SqliteHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_servicio)

        dbHelper = SqliteHelper(this)

        val proveedorId = intent.getLongExtra("proveedorId", -1)
        val usuarioActual = intent.getStringExtra("usuario") ?: "desconocido"
        val rolUsuario = intent.getStringExtra("rol") ?: "desconocido"

        val etCodigo = findViewById<EditText>(R.id.txnCodigoSP)
        val etNombre = findViewById<EditText>(R.id.txtNombreSP)
        val etTipo = findViewById<EditText>(R.id.txtTipoSP)
        val etCosto = findViewById<EditText>(R.id.txnCostoSP)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrarSP)
        val btnRegresar = findViewById<Button>(R.id.btnRegresarSP)

        FirestoreCounter.obtenerSiguienteCodigoServicio { codigo ->
            etCodigo.setText(codigo)
            etCodigo.isEnabled = false
        }

        btnRegistrar.setOnClickListener {
            val codigo = etCodigo.text.toString()
            val nombre = etNombre.text.toString()
            val tipo = etTipo.text.toString()
            val costo = etCosto.text.toString().toDoubleOrNull() ?: 0.0

            if (nombre.isBlank() || tipo.isBlank()) {
                Toast.makeText(this, "Completa los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val id = dbHelper.registrarServicio(proveedorId, codigo, nombre, tipo, costo)

            if (id > 0) {
                dbHelper.registrarAuditoria(
                    usuarioActual, rolUsuario,
                    "Registro", "Servicio",
                    "Servicio registrado: $codigo - $nombre"
                )

                Toast.makeText(this, "Servicio registrado", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        btnRegresar.setOnClickListener { finish() }
    }
}