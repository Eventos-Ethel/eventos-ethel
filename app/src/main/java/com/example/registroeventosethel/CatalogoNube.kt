package com.example.registroeventosethel

import android.graphics.Color
import android.graphics.Typeface
import android.text.Editable
import android.text.TextWatcher
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.DocumentSnapshot

object CatalogoNube {
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()
    private val col get() = db.collection("catalogo_v2")
    private val vino = Color.rgb(153, 30, 44)
    private val texto = Color.rgb(35, 30, 32)
    private val campos = listOf("nombre", "tipo", "direccion", "provincia", "distrito", "telefono", "correo", "servicioNombre", "servicioTipo", "costo")
    private val etiquetas = listOf("Nombre del proveedor", "Tipo de proveedor", "Dirección", "Provincia", "Distrito", "Teléfono", "Correo", "Nombre del servicio", "Tipo de servicio", "Precio del servicio (S/)")
    private fun vivo(a: AppCompatActivity, uid: String) = !a.isFinishing && !a.isDestroyed && auth.currentUser?.uid == uid
    private fun aviso(a: AppCompatActivity, s: String) { if (!a.isFinishing && !a.isDestroyed) Toast.makeText(a, s, Toast.LENGTH_LONG).show() }
    private fun dp(a: AppCompatActivity, n: Int) = (n * a.resources.displayMetrics.density + .5f).toInt()
    private fun titulo(a: AppCompatActivity, s: String, grande: Boolean = false) = TextView(a).apply {
        text = s; setTextColor(texto); textSize = if (grande) 24f else 15f
        if (grande) setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(a, 8), 0, dp(a, 8))
    }
    private fun boton(a: AppCompatActivity, s: String, click: () -> Unit) = Button(a).apply {
        text = s; isAllCaps = false; setTextColor(Color.WHITE); backgroundTintList = android.content.res.ColorStateList.valueOf(vino)
        minHeight = dp(a, 48); setOnClickListener { click() }
    }
    private fun pantalla(a: AppCompatActivity, encabezado: String): LinearLayout {
        val root = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(250,248,246)); setPadding(dp(a,20),dp(a,12),dp(a,20),dp(a,12)) }
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val b = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars() or androidx.core.view.WindowInsetsCompat.Type.ime())
            v.setPadding(dp(a,20)+b.left, dp(a,12)+b.top,dp(a,20)+b.right,dp(a,12)+b.bottom); insets
        }
        root.addView(titulo(a, encabezado, true)); a.setContentView(root); androidx.core.view.ViewCompat.requestApplyInsets(root); return root
    }
    private fun miembro(a: AppCompatActivity, ok: (String, Boolean) -> Unit) {
        val uid = auth.currentUser?.uid ?: run { aviso(a,"Inicia sesión primero"); a.finish(); return }
        db.collection("miembros_app").document(uid).get(Source.SERVER).addOnSuccessListener { d ->
            if (!vivo(a,uid)) return@addOnSuccessListener
            val rol = d.getString("rol")
            if (d.getBoolean("activo") == true && rol in listOf("admin", "colaborador")) ok(uid,rol == "admin")
            else { aviso(a,"Acceso no autorizado"); a.finish() }
        }.addOnFailureListener { if (vivo(a,uid)) { aviso(a,"No se pudo verificar el permiso"); a.finish() } }
    }
    fun registro(a: AppCompatActivity) {
        val root = pantalla(a,"Nuevo proveedor y servicio")
        root.addView(titulo(a,"Verificando permisos…"))
        root.addView(boton(a,"Regresar") { a.finish() })
        miembro(a) { uid, _ -> formulario(a,uid,null) }
    }
    private fun formulario(a: AppCompatActivity, uid: String, doc: DocumentSnapshot?) {
        val root = pantalla(a,if (doc == null) "Nuevo proveedor" else "Editar proveedor")
        val scroll = ScrollView(a).apply { isFillViewport = true }
        val body = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(body); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val entradas = campos.mapIndexed { i, campo ->
            if (i == 7) body.addView(titulo(a,"Servicio asociado",true))
            body.addView(titulo(a,etiquetas[i]))
            EditText(a).apply {
                setSingleLine(true); setTextColor(texto); setHintTextColor(Color.DKGRAY)
                hint = etiquetas[i]; inputType = when (campo) { "costo" -> InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL; "telefono" -> InputType.TYPE_CLASS_PHONE; "correo" -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS; else -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES }
                setText(if (campo == "costo") doc?.getDouble(campo)?.toString() ?: "" else doc?.getString(campo) ?: "")
                body.addView(this,LinearLayout.LayoutParams(-1,-2))
            }
        }
        val guardar = boton(a,"Guardar en la nube") {}
        root.addView(guardar); root.addView(boton(a,"Regresar") { if (doc == null) a.finish() else lista(a) })
        guardar.setOnClickListener {
            if (!vivo(a,uid)) return@setOnClickListener
            val valores = entradas.map { it.text.toString().trim() }
            val costo = valores.last().replace(',','.').toDoubleOrNull()
            val limites = listOf(150,100,300,100,100,30,150,150,100)
            if (valores[0].isBlank() || valores[1].isBlank() || valores[7].isBlank() || valores[8].isBlank() || limites.indices.any { valores[it].length > limites[it] } || costo == null || !costo.isFinite() || costo !in 0.0..100000000.0) {
                aviso(a,"Revisa nombre, tipos, servicio y precio"); return@setOnClickListener
            }
            val data = mutableMapOf<String,Any>()
            for (i in 0..8) data[campos[i]] = valores[i]
            data["costo"] = costo
            data["actualizadoEn"] = FieldValue.serverTimestamp()
            guardar.isEnabled = false
            val tarea = if (doc == null) {
                data["uid"] = uid; data["creadoEn"] = FieldValue.serverTimestamp(); HistorialNube.crear(col.document(), data)
            } else HistorialNube.editar(col.document(doc.id), data)
            tarea.addOnSuccessListener { if (vivo(a,uid)) { aviso(a,"Proveedor y servicio guardados"); if (doc == null) a.finish() else lista(a) } }
                .addOnFailureListener { if (vivo(a,uid)) { guardar.isEnabled = true; aviso(a,"No se pudo guardar. Revisa permisos y conexión") } }
        }
    }
    fun lista(a: AppCompatActivity) {
        val root = pantalla(a,"Proveedores y servicios")
        val estado = titulo(a,"Cargando catálogo…"); root.addView(estado)
        val lista = ListView(a); root.addView(lista,LinearLayout.LayoutParams(-1,0,1f))
        root.addView(boton(a,"Actualizar") { CatalogoNube.lista(a) }); root.addView(boton(a,"Regresar") { a.finish() })
        miembro(a) { uid, admin ->
            col.get(Source.SERVER).addOnSuccessListener { snap ->
                if (!vivo(a,uid) || !lista.isAttachedToWindow) return@addOnSuccessListener
                val docs = snap.documents.sortedBy { it.getString("nombre")?.lowercase() ?: "" }
                estado.text = if (docs.isEmpty()) "Todavía no hay proveedores" else "${docs.size} proveedores · Pulsa para ver detalles"
                lista.adapter = ArrayAdapter(a, android.R.layout.simple_list_item_1, docs.map { d -> "${d.getString("nombre")}\n${d.getString("servicioNombre")} · S/ %.2f".format(d.getDouble("costo") ?: 0.0) })
                lista.setOnItemClickListener { _,_,pos,_ ->
                    val d = docs[pos]
                    val mensaje = campos.joinToString("\n") { k -> "${etiquetas[campos.indexOf(k)]}: ${d.get(k) ?: ""}" }
                    val dialogo = AlertDialog.Builder(a).setTitle(d.getString("nombre") ?: "Proveedor").setMessage(mensaje).setNegativeButton("Cerrar",null)
                    if (admin) dialogo.setPositiveButton("Editar") { _,_ -> formulario(a,uid,d) }.setNeutralButton("Eliminar") { _,_ ->
                        AlertDialog.Builder(a).setTitle("Eliminar proveedor y servicio").setMessage("Los eventos guardados conservan su presupuesto histórico.").setNegativeButton("Cancelar",null).setPositiveButton("Eliminar") { _,_ ->
                            HistorialNube.eliminar(col.document(d.id)).addOnSuccessListener { if (vivo(a,uid)) CatalogoNube.lista(a) }.addOnFailureListener { aviso(a,"No se pudo eliminar") }
                        }.show()
                    }
                    dialogo.show()
                }
            }.addOnFailureListener { if (vivo(a,uid)) estado.text = "No se pudo cargar el catálogo" }
        }
    }
    fun seleccionar(a: AppCompatActivity, exito: () -> Unit) {
        a.setContentView(R.layout.activity_servicio_evento)
        val lista = a.findViewById<ListView>(R.id.listView)
        val costo = a.findViewById<EditText>(R.id.txndCostoEventoSE)
        val total = a.findViewById<TextView>(R.id.txvCostoSE)
        val guardar = a.findViewById<Button>(R.id.btnRegistrarSE)
        a.findViewById<Button>(R.id.btnRegresarSE).setOnClickListener { a.finish() }
        guardar.isEnabled = false; total.text = "Cargando catálogo…"
        miembro(a) { uid, _ ->
            col.get(Source.SERVER).addOnSuccessListener { snap ->
                if (!vivo(a,uid)) return@addOnSuccessListener
                val servicios = snap.documents.sortedBy { it.getString("nombre") ?: "" }.map { d ->
                    Servicio(codigo = d.id, nombre = "${d.getString("servicioNombre") ?: "Servicio"} · ${d.getString("nombre") ?: ""}", tipo = d.getString("servicioTipo") ?: "", costo = d.getDouble("costo") ?: 0.0)
                }
                lista.choiceMode = ListView.CHOICE_MODE_MULTIPLE
                lista.adapter = ArrayAdapter(a, android.R.layout.simple_list_item_multiple_choice, servicios.map { "${it.nombre} · S/ %.2f".format(it.costo) })
                fun elegidos() = servicios.filterIndexed { i, _ -> lista.isItemChecked(i) }
                fun importe() = costo.text.toString().trim().replace(',','.').let { if (it.isEmpty()) 0.0 else it.toDoubleOrNull() }
                fun actualizar() { val propio = importe(); total.text = if (propio == null || !propio.isFinite() || propio < 0) "Precio inválido" else "S/ %.2f".format(propio + elegidos().sumOf { it.costo }) }
                lista.setOnItemClickListener { _,_,_,_ -> actualizar() }
                costo.addTextChangedListener(object: TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                    override fun afterTextChanged(s: Editable?) { actualizar() }
                })
                guardar.isEnabled = true; actualizar()
                if (servicios.isEmpty()) aviso(a,"Catálogo vacío. Puedes registrar un evento sin servicios")
                guardar.setOnClickListener {
                    val propio = importe()
                    if (!vivo(a,uid) || propio == null || !propio.isFinite() || propio < 0) { aviso(a,"Revisa el precio"); return@setOnClickListener }
                    val sel = elegidos()
                    EventosNube.registrar(a,a.intent,sel,propio + sel.sumOf { it.costo },guardar,exito)
                }
            }.addOnFailureListener { if (vivo(a,uid)) { total.text = "Error al cargar catálogo"; aviso(a,"Regresa e intenta de nuevo") } }
        }
    }
}
