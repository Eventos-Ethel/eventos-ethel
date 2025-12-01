package com.example.registroeventosethel

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.jhonboop.eventosethel.FirestoreHelper
import com.example.registroeventosethel.firebase.FirestoreCounter

class AgregarServicio : AppCompatActivity() {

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

        // Obtener código global de Firestore (con fallback local)
        FirestoreCounter.obtenerSiguienteCodigoServicio { codigo ->
            if (codigo == "SERVERR") {
                etCodigo.setText(dbHelper.generarCodigoServicio())
            } else {
                etCodigo.setText(codigo)
            }
            etCodigo.isEnabled = false
        }

        btnRegistrar.setOnClickListener {

            val codigo = etCodigo.text.toString()
            val nombre = etNombre.text.toString()
            val tipo = etTipo.text.toString()
            val costo = etCosto.text.toString().toDoubleOrNull() ?: 0.0

            if (proveedorId == -1L || nombre.isBlank() || tipo.isBlank()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 1. Guardar en SQLite
            val idServicio = dbHelper.registrarServicio(proveedorId, codigo, nombre, tipo, costo)

            if (idServicio == -1L) {
                Toast.makeText(this, "Error al guardar localmente", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2. Lógica Inteligente para Firestore
            val proveedor = dbHelper.obtenerProveedorPorId(proveedorId)

            if (proveedor != null) {
                if (proveedor.firestoreId.isNotBlank()) {
                    // Caso ideal: El proveedor ya tiene ID de nube
                    FirestoreHelper.firestoreServicios.guardarServicio(
                        proveedor.firestoreId,
                        Servicio(idServicio, codigo, nombre, tipo, costo, proveedorId)
                    )
                } else {
                    // Caso de Emergencia: El proveedor existe localmente pero no tiene ID de nube.
                    // Lo subimos ahora mismo para poder guardarle el servicio.
                    FirestoreHelper.proveedores.subirProveedor(proveedor) // Genera el ID
                    dbHelper.actualizarProveedor(proveedor) // Guardamos ese ID en el celular

                    // Ahora sí guardamos el servicio
                    FirestoreHelper.firestoreServicios.guardarServicio(
                        proveedor.firestoreId,
                        Servicio(idServicio, codigo, nombre, tipo, costo, proveedorId)
                    )
                }
            }

            // 3. Auditoría
            dbHelper.registrarAuditoria(
                usuario = usuarioActual,
                rol = rolUsuario,
                accion = "Registro",
                entidad = "Servicio",
                detalle = "Servicio registrado: $nombre ($codigo)"
            )

            Toast.makeText(this, "Servicio registrado", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnRegresar.setOnClickListener { finish() }
    }
}