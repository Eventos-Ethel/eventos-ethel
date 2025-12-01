package com.example.registroeventosethel.firebase

import android.content.ContentValues
import android.content.Context
import android.util.Log
import com.example.registroeventosethel.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class FirestoreManager(private val context: Context) {

    private val dbFirestore = FirebaseFirestore.getInstance()
    private val dbLocal = SqliteHelper(context)

    // ============================================================
    //  USUARIOS
    // ============================================================

    fun syncUsuario(usuario: Usuario) {
        val data = hashMapOf(
            "nombreCompleto" to usuario.NombreCompleto,
            "nombreUsuario" to usuario.NombreUsuario,
            "contraseña" to usuario.Contraseña,
            "esAdmin" to usuario.esAdmin
        )

        dbFirestore.collection("usuarios")
            .document(usuario.NombreUsuario)
            .set(data, SetOptions.merge())
    }

    // ============================================================
    //  PROVEEDORES
    // ============================================================

    fun syncProveedor(proveedor: Proveedor) {
        dbFirestore.collection("proveedores")
            .document(proveedor.id.toString())
            .set(proveedor, SetOptions.merge())
            .addOnSuccessListener { Log.d("FIRESTORE", "Proveedor sincronizado") }
            .addOnFailureListener { Log.e("FIRESTORE", "Error al sync proveedor: $it") }
    }

    fun escucharProveedores() {
        dbFirestore.collection("proveedores")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                for (doc in snapshot.documents) {
                    val prov = doc.toObject(Proveedor::class.java) ?: continue

                    val values = ContentValues().apply {
                        put("id", prov.id)
                        put("codigo", prov.codigo)
                        put("tipo", prov.tipo)
                        put("nombre", prov.nombre)
                        put("direccion", prov.direccion)
                        put("provincia", prov.provincia)
                        put("distrito", prov.distrito)
                        put("telefono", prov.telefono)
                        put("correo", prov.correo)
                        put("precio", prov.precio)
                    }

                    dbLocal.writableDatabase.insertWithOnConflict(
                        "proveedores",
                        null,
                        values,
                        5 // REPLACE
                    )
                }
            }
    }

    // ============================================================
    //  SERVICIOS
    // ============================================================

    fun syncServicio(servicio: Servicio) {
        dbFirestore.collection("servicios")
            .document(servicio.id.toString())
            .set(servicio, SetOptions.merge())
    }
    fun escucharServicios() {
        dbFirestore.collection("servicios")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot == null) return@addSnapshotListener

                for (doc in snapshot.documents) {
                    val serv = doc.toObject(Servicio::class.java) ?: continue

                    // 1. Encontrar al proveedor dueño
                    val fsIdProveedor = doc.getString("proveedorFirestoreId") ?: ""
                    var idLocalProveedor = 0L
                    if (fsIdProveedor.isNotEmpty()) {
                        val cursor = dbLocal.readableDatabase.rawQuery(
                            "SELECT id FROM proveedores WHERE firestoreId = ? LIMIT 1",
                            arrayOf(fsIdProveedor)
                        )
                        if (cursor.moveToFirst()) {
                            idLocalProveedor = cursor.getLong(0)
                        }
                        cursor.close()
                    }
                    // Si encontramos proveedor, asignamos. Si no, queda en 0 (huérfano temporal)
                    if (idLocalProveedor != 0L) serv.idProveedor = idLocalProveedor

                    // 2. BUSCAR SI YA EXISTE ESTE SERVICIO POR SU CÓDIGO (SERV001)
                    var idLocalServicio = -1L
                    val cursorServ = dbLocal.readableDatabase.rawQuery(
                        "SELECT id FROM servicios WHERE codigo = ? LIMIT 1",
                        arrayOf(serv.codigo)
                    )
                    if (cursorServ.moveToFirst()) {
                        idLocalServicio = cursorServ.getLong(0)
                    }
                    cursorServ.close()

                    val cv = ContentValues().apply {
                        put("codigo", serv.codigo)
                        put("nombre", serv.nombre)
                        put("tipo", serv.tipo)
                        put("costo", serv.costo)
                        put("id_proveedor", serv.idProveedor)
                        // No ponemos "id" aquí, dejamos que SQLite lo maneje si es nuevo
                    }

                    if (idLocalServicio != -1L) {
                        // YA EXISTE -> ACTUALIZAR
                        dbLocal.writableDatabase.update("servicios", cv, "id = ?", arrayOf(idLocalServicio.toString()))
                    } else {
                        // NO EXISTE -> INSERTAR
                        dbLocal.writableDatabase.insert("servicios", null, cv)
                    }
                }
            }
    }

    // ============================================================
    //  EVENTOS
    // ============================================================

    fun syncEvento(evento: Evento) {
        dbFirestore.collection("eventos")
            .document(evento.id.toString()) // Usamos ID local como ID de documento
            .set(evento, SetOptions.merge())
            .addOnSuccessListener { Log.d("SYNC", "Evento ${evento.id} subido correctamente") }
            .addOnFailureListener { e -> Log.e("SYNC", "Error subiendo evento", e) }
    }

    fun syncEventoServicios(idEvento: Long, listaServiciosIds: List<Long>) {
        val batch = dbFirestore.batch()

        listaServiciosIds.forEach { idServicio ->
            // Creamos una clave única para que no se duplique: "EventoID_ServicioID"
            val docId = "${idEvento}_${idServicio}"
            val docRef = dbFirestore.collection("evento_servicio").document(docId)

            val map = hashMapOf(
                "id_evento" to idEvento,
                "id_servicio" to idServicio
            )
            batch.set(docRef, map)
        }

        batch.commit()
            .addOnSuccessListener { Log.d("SYNC", "Relaciones Evento-Servicio guardadas") }
            .addOnFailureListener { e -> Log.e("SYNC", "Error guardando relaciones", e) }
    }

    fun eliminarEvento(idEvento: Long) {
        // 1. Borrar el evento
        dbFirestore.collection("eventos").document(idEvento.toString()).delete()

        // 2. (Opcional) Aquí deberíamos buscar y borrar las relaciones en "evento_servicio"
        // pero por ahora con borrar el evento principal es suficiente para que no aparezca.
    }

    fun escucharEventos() {
        dbFirestore.collection("eventos")
            .addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) {
                    Log.e("SYNC", "Error escuchando eventos", e)
                    return@addSnapshotListener
                }

                for (doc in snapshot.documents) {
                    val evento = doc.toObject(Evento::class.java) ?: continue

                    // Usamos el ID del documento como ID del evento
                    // (Para asegurar que sea el mismo en todos los celulares)
                    try {
                        evento.id = doc.id.toLong()
                    } catch (e: Exception) {
                        // Si el ID no es número, lo ignoramos o generamos uno nuevo
                        continue
                    }

                    val cv = ContentValues().apply {
                        put("id", evento.id)
                        put("nombreCliente", evento.nombreCliente)
                        put("dni", evento.dni)
                        put("celular", evento.celular)
                        put("descripcion", evento.descripcion)
                        put("fecha", evento.fecha)
                        put("hora", evento.hora)
                        put("tipo", evento.tipo)
                        put("invitados", evento.invitados)
                        put("ubicacion", evento.ubicacion)
                        put("precio", evento.precio)
                        // id_servicio lo dejamos tal cual o en -1 si no lo usas en el objeto
                    }

                    // Guardamos en SQLite (Si ya existe, se actualiza)
                    dbLocal.writableDatabase.insertWithOnConflict(
                        "eventos",
                        null,
                        cv,
                        android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
                    )
                }
            }
    }

    // ============================================================
    //  AUDITORIA
    // ============================================================

    fun syncAuditoria(a: Auditoria) {
        dbFirestore.collection("auditoria")
            .add(a)
    }

}
