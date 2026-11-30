package com.example.registroeventosethel

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ServicioEventoAdmin : AppCompatActivity() {
    private lateinit var dbHelper: SqliteHelper
    private lateinit var listView: ListView
    private lateinit var costoEvento: EditText
    private lateinit var txvCostoSE: TextView
    private lateinit var selectedItems: MutableSet<Int>
    private lateinit var usuario: String
    private lateinit var rol: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_servicio_evento)

        dbHelper = SqliteHelper(this)
        listView = findViewById(R.id.listView)
        costoEvento = findViewById(R.id.txndCostoEventoSE)
        txvCostoSE = findViewById(R.id.txvCostoSE)
        selectedItems = mutableSetOf()

        usuario = intent.getStringExtra("usuario") ?: "desconocido"
        rol = intent.getStringExtra("rol") ?: "desconocido"

        val servicios = dbHelper.obtenerServicios()

        listView.adapter = object : BaseAdapter() {
            override fun getCount() = servicios.size
            override fun getItem(position: Int) = servicios[position]
            override fun getItemId(position: Int) = position.toLong()

            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val view = layoutInflater.inflate(android.R.layout.simple_list_item_multiple_choice, parent, false)
                val servicio = servicios[position]
                val textView = view.findViewById<TextView>(android.R.id.text1)
                textView.text = "${servicio.nombre} - S/ ${servicio.costo}"
                listView.setItemChecked(position, selectedItems.contains(position))
                return view
            }
        }

        listView.choiceMode = ListView.CHOICE_MODE_MULTIPLE

        // Actualizar el total cuando se seleccione un servicio
        listView.setOnItemClickListener { _, _, _, _ ->
            actualizarCostoTotal(servicios)
        }

        // También actualizar cuando se escriba el costo propio
        costoEvento.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                actualizarCostoTotal(servicios)
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        val btnRegresarSE = findViewById<Button>(R.id.btnRegresarSE)
        val btnRegistrarSE = findViewById<Button>(R.id.btnRegistrarSE)

        btnRegresarSE.setOnClickListener {
            val intent = Intent(this, RegistroEventoAdmin::class.java).apply {
                putExtra("nombre", intent.getStringExtra("nombre"))
                putExtra("dni", intent.getStringExtra("dni"))
                putExtra("celular", intent.getStringExtra("celular"))
                putExtra("descripcion", intent.getStringExtra("descripcion"))
                putExtra("fecha", intent.getStringExtra("fecha"))
                putExtra("hora", intent.getStringExtra("hora"))
                putExtra("tipo", intent.getStringExtra("tipo"))
                putExtra("invitados", intent.getIntExtra("invitados", 0))
                putExtra("ubicacion", intent.getStringExtra("ubicacion"))
                putExtra("usuario", usuario)
                putExtra("rol", rol)
            }
            startActivity(intent)
            finish()
        }

        btnRegistrarSE.setOnClickListener {
            val checkedPositions = listView.checkedItemPositions
            val serviciosSeleccionados = mutableListOf<Servicio>()
            for (i in 0 until servicios.size) {
                if (checkedPositions.get(i)) {
                    serviciosSeleccionados.add(servicios[i])
                }
            }

            val precioUsuario = costoEvento.text.toString().toDoubleOrNull() ?: 0.0
            val sumaServicios = serviciosSeleccionados.sumOf { it.costo }
            val total = precioUsuario + sumaServicios

            EventosNube.registrar(this, intent, serviciosSeleccionados, total, btnRegistrarSE) {
                val siguiente = Intent(this, PPAdmin::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("usuario", com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email ?: "")
                    putExtra("rol", "Administrador")
                }
                startActivity(siguiente)
                finish()
            }
        }
    }

    private fun actualizarCostoTotal(servicios: List<Servicio>) {
        val checkedPositions = listView.checkedItemPositions
        var sumaServicios = 0.0
        for (i in 0 until servicios.size) {
            if (checkedPositions.get(i)) {
                sumaServicios += servicios[i].costo
            }
        }
        val costoPropio = costoEvento.text.toString().toDoubleOrNull() ?: 0.0
        val total = sumaServicios + costoPropio

        txvCostoSE.text = "S/ %.2f".format(total)
    }
}