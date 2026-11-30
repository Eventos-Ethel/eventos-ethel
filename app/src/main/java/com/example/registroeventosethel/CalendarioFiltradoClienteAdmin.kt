package com.example.registroeventosethel

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CalendarioFiltradoClienteAdmin : AppCompatActivity() {

    private lateinit var editTextBuscarCliente: EditText
    private lateinit var recyclerViewEventos: RecyclerView
    private lateinit var btnRegresar: Button

    private var solicitud = 0
    private lateinit var eventosAdapter: EventosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendario_filtrado_cliente)

        editTextBuscarCliente = findViewById(R.id.editTextBuscarCliente)
        recyclerViewEventos = findViewById(R.id.recyclerViewEventosFiltrados)
        btnRegresar = findViewById(R.id.btnRegresarEF1)

        eventosAdapter = EventosAdapter(emptyList())
        recyclerViewEventos.layoutManager = LinearLayoutManager(this)
        recyclerViewEventos.adapter = eventosAdapter

        // Escucha los cambios de texto automáticamente
        editTextBuscarCliente.setOnEditorActionListener { v, _, _ ->
            val nombre = v.text.toString().trim()
            buscarEventosPorCliente(nombre)
            true
        }

        btnRegresar.setOnClickListener {
            finish()
        }
    }

    private fun buscarEventosPorCliente(nombre: String) {
        val actual = ++solicitud
        eventosAdapter.actualizarLista(emptyList())
        if (nombre.isBlank()) {
            Toast.makeText(this, "Ingrese un nombre", Toast.LENGTH_SHORT).show()
            return
        }
        CalendarioNube.cargar(this, true, { lista ->
            if (actual == solicitud) {
                val eventos = lista.filter { it.nombreCliente.contains(nombre, ignoreCase = true) }
                eventosAdapter.actualizarLista(eventos)
                if (eventos.isEmpty()) Toast.makeText(this, "No se encontraron eventos", Toast.LENGTH_SHORT).show()
            }
        }, {
            if (actual == solicitud) Toast.makeText(this, "No se pudo consultar la nube", Toast.LENGTH_LONG).show()
        })
    }
}