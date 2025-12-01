package com.example.registroeventosethel

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.jhonboop.eventosethel.FirestoreHelper
import android.util.Log

class ListaProveedores : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_proveedores)

        val db = SqliteHelper(this)
        val btnRegresarLP = findViewById<Button>(R.id.btnRegresarLP)
        val proveedores = db.obtenerProveedores().toMutableList()
        val gridView = findViewById<GridView>(R.id.gridViewProveedores)

        val usuario = intent.getStringExtra("usuario") ?: "desconocido"
        val rol = intent.getStringExtra("rol") ?: "desconocido"

        val adapter = object : BaseAdapter() {
            override fun getCount() = proveedores.size
            override fun getItem(position: Int) = proveedores[position]
            override fun getItemId(position: Int) = proveedores[position].id

            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val view = convertView ?: layoutInflater.inflate(R.layout.item_proveedor, parent, false)
                val p = proveedores[position]

                // IMPORTANT: p.id ya debe ser el id local (actualizado en el paso de sincronización más abajo)
                val servicios = db.obtenerServiciosPorProveedor(p.id)
                val servicio = servicios.firstOrNull()

                val tipoServicio = servicio?.tipo ?: "Sin servicio"
                val precioServicio = servicio?.costo?.let { "S/ $it" } ?: "S/ 0.00"

                view.findViewById<TextView>(R.id.tvNombreProveedor).text = p.nombre
                view.findViewById<TextView>(R.id.tvServicioProveedor).text = "$tipoServicio - $precioServicio"
                view.findViewById<TextView>(R.id.tvTelefonoProveedor).text = "📞 ${p.telefono}"

                view.findViewById<Button>(R.id.btnEditar).setOnClickListener {
                    val intent = Intent(this@ListaProveedores, EditarProveedores::class.java)
                    intent.putExtra("proveedorId", p.id)
                    intent.putExtra("usuario", usuario)
                    intent.putExtra("rol", rol)
                    startActivity(intent)
                }

                view.findViewById<Button>(R.id.btnEliminar).setOnClickListener {
                    AlertDialog.Builder(this@ListaProveedores)
                        .setTitle("¿Eliminar proveedor?")
                        .setMessage("¿Deseas eliminar este proveedor y su servicio asociado?")
                        .setPositiveButton("Sí") { _, _ ->

                            // 1. OBTENER SERVICIOS DEL PROVEEDOR (Localmente)
                            val serviciosAsociados = db.obtenerServiciosPorProveedor(p.id)

                            // 2. BORRAR SERVICIOS EN FIRESTORE (Uno por uno)
                            serviciosAsociados.forEach { servicio ->
                                // Usamos la nueva función que borra de la colección raíz
                                com.jhonboop.eventosethel.FirestoreHelper.firestoreServicios.eliminarServicio(servicio.id)
                            }

                            // 3. BORRAR PROVEEDOR EN FIRESTORE
                            if (p.firestoreId.isNotBlank()) {
                                com.jhonboop.eventosethel.FirestoreHelper.firestoreProveedores.eliminarProveedor(p)
                            }

                            // 4. BORRAR TODO LOCALMENTE (SQLite)
                            db.eliminarServiciosPorProveedor(p.id)
                            db.eliminarProveedor(p.id)

                            // Actualizar la lista visual
                            proveedores.removeAt(position)
                            notifyDataSetChanged()
                            Toast.makeText(this@ListaProveedores, "Proveedor y servicios eliminados", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                }

                return view
            }
        }

        gridView.adapter = adapter

        // SINCRONIZAR FIRESTORE → SQLITE + LISTA
        FirestoreHelper.db.collection("proveedores")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e("SYNC", "Error escuchando proveedores: ", e)
                    return@addSnapshotListener
                }

                if (snapshot == null) return@addSnapshotListener

                // Limpiar lista local y volver a construirla con la info de Firestore (y sincronizar SQLite)
                proveedores.clear()

                for (doc in snapshot.documents) {
                    val proveedorFromFs = doc.toObject(Proveedor::class.java) ?: continue
                    proveedorFromFs.firestoreId = doc.id

                    // insertar o actualizar en la BD local; esta función asigna proveedor.id correctamente
                    db.actualizarOCrearProveedor(proveedorFromFs)

                    // Ahora proveedorFromFs.id tiene el id local si el método lo modificó
                    // Volver a leer del local para asegurar todos los campos locales (incl. id)
                    val proveedorLocal = db.obtenerProveedorPorCodigo(proveedorFromFs.codigo) ?: proveedorFromFs

                    proveedores.add(proveedorLocal)
                }

                // Finalmente notificar al adapter
                runOnUiThread { adapter.notifyDataSetChanged() }
            }

        btnRegresarLP.setOnClickListener {
            val intent = Intent(this, PantallaPrincipal::class.java)
            intent.putExtra("usuario", usuario)
            intent.putExtra("rol", rol)
            startActivity(intent)
        }
    }
}