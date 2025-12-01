package com.example.registroeventosethel

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.registroeventosethel.firebase.FirestoreCounter

class EditarServicioProvAdmin : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_servicio)

        val db = SqliteHelper(this)
        val proveedorId = intent.getLongExtra("proveedorId", -1)
        val usuarioActual = intent.getStringExtra("usuario") ?: "desconocido"
        val rolUsuario = intent.getStringExtra("rol") ?: "desconocido"

        val servicio = db.obtenerServicioPorProveedorId(proveedorId)

        val etCodigo = findViewById<EditText>(R.id.txnCodigoSP)
        val etNombre = findViewById<EditText>(R.id.txtNombreSP)
        val etTipo = findViewById<EditText>(R.id.txtTipoSP)
        val etCosto = findViewById<EditText>(R.id.txnCostoSP)
        val btnGuardar = findViewById<Button>(R.id.btnRegistrarSP)
        val btnRegresar = findViewById<Button>(R.id.btnRegresarSP)

        if (servicio != null) {
            etCodigo.setText(servicio.codigo)
        } else {
            FirestoreCounter.obtenerSiguienteCodigoServicio { codigo ->
                etCodigo.setText(codigo)
            }
        }

        etCodigo.isEnabled = false

        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString()
            val tipo = etTipo.text.toString()
            val costo = etCosto.text.toString().toDoubleOrNull() ?: 0.0

            if (servicio != null) {
                db.actualizarServicio(servicio.id, nombre, tipo, costo)

                db.registrarAuditoria(
                    usuarioActual, rolUsuario,
                    "Modificación", "Servicio",
                    "Actualizado: ${servicio.codigo}"
                )

                Toast.makeText(this, "Servicio actualizado", Toast.LENGTH_SHORT).show()
            } else {
                val codigo = etCodigo.text.toString()
                db.registrarServicio(proveedorId, codigo, nombre, tipo, costo)

                db.registrarAuditoria(
                    usuarioActual, rolUsuario,
                    "Registro", "Servicio",
                    "Registrado: $codigo"
                )

                Toast.makeText(this, "Servicio registrado", Toast.LENGTH_SHORT).show()
            }
            finish()
        }

        btnRegresar.setOnClickListener { finish() }
    }
}