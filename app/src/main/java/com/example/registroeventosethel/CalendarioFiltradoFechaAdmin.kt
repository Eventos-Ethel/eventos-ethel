package com.example.registroeventosethel

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.time.ZoneId
import java.util.*

class CalendarioFiltradoFechaAdmin : AppCompatActivity() {

    private lateinit var editTextFechaInicio: EditText
    private lateinit var editTextFechaFin: EditText
    private lateinit var btnFiltrar: Button
    private lateinit var btnRegresar: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EventosAdapter
    private var solicitud = 0

    private val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendario_filtrado_fecha)

        editTextFechaInicio = findViewById(R.id.editTextFechaInicio)
        editTextFechaFin = findViewById(R.id.editTextFechaFin)
        btnFiltrar = findViewById(R.id.btnFiltrar)
        btnRegresar = findViewById(R.id.btnRegresarEF2)
        recyclerView = findViewById(R.id.recyclerViewEventosFecha)


        adapter = EventosAdapter(emptyList())
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        editTextFechaInicio.setOnClickListener { mostrarDatePicker(editTextFechaInicio) }
        editTextFechaFin.setOnClickListener { mostrarDatePicker(editTextFechaFin) }

        btnFiltrar.setOnClickListener {
            aplicarFiltroPorFechas()
        }

        btnRegresar.setOnClickListener {
            finish()
        }
    }

    private fun mostrarDatePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            calendar.set(year, month, day)
            editText.setText(formatoFecha.format(calendar.time))
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun aplicarFiltroPorFechas() {
        val actual = ++solicitud
        adapter.actualizarLista(emptyList())
        val inicio = CalendarioNube.fecha(editTextFechaInicio.text.toString())
        val fin = CalendarioNube.fecha(editTextFechaFin.text.toString())
        if (inicio == null || fin == null || inicio.isAfter(fin)) {
            Toast.makeText(this, "Selecciona un rango de fechas valido", Toast.LENGTH_SHORT).show()
            return
        }
        CalendarioNube.cargar(this, true, { lista ->
            if (actual == solicitud) {
                val eventos = lista.filter { evento ->
                    val fecha = CalendarioNube.fecha(evento.fecha)
                    fecha != null && !fecha.isBefore(inicio) && !fecha.isAfter(fin)
                }
                adapter.actualizarLista(eventos)
                if (eventos.isEmpty()) Toast.makeText(this, "No hay eventos en el rango", Toast.LENGTH_SHORT).show()
            }
        }, {
            if (actual == solicitud) Toast.makeText(this, "No se pudo consultar la nube", Toast.LENGTH_LONG).show()
        })
    }
}