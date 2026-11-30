package com.example.registroeventosethel

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import android.graphics.Color
import java.text.SimpleDateFormat
import java.util.*

class CalendarioAdmin : AppCompatActivity() {

    private lateinit var calendarView: MaterialCalendarView
    private var eventosNube = emptyList<Evento>()
    private var cargado = false
    private var solicitud = 0

    private val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val fechasConEventos = mutableSetOf<CalendarDay>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendario)

        calendarView = findViewById(R.id.calendarView)
        val btnRegresar = findViewById<Button>(R.id.btnRegresarPP)
        val btnFiltradoCliente = findViewById<Button>(R.id.btnIrAFiltradoCliente)
        val btnFiltradoFecha = findViewById<Button>(R.id.btnIrAFiltradoFecha)


        // Mostrar detalles al hacer clic en una fecha
        calendarView.setOnDateChangedListener { _, date, _ ->
            val fechaSeleccionada = String.format(Locale.ROOT, "%02d/%02d/%d", date.day, date.month, date.year)
            if (!cargado) {
                Toast.makeText(this, "Calendario aun no disponible", Toast.LENGTH_SHORT).show()
                return@setOnDateChangedListener
            }
            val dia = java.time.LocalDate.of(date.year, date.month, date.day)
            val eventosDelDia = eventosNube.filter { CalendarioNube.fecha(it.fecha) == dia }

            if (eventosDelDia.isNotEmpty()) {
                val detalles = eventosDelDia.joinToString("\n\n") { evento ->
                    """
                        📌 Cliente: ${evento.nombreCliente}
                        📍 Lugar: ${evento.ubicacion}
                        ⏰ Hora: ${evento.hora}
                        📞 Celular: ${evento.celular}
                    """.trimIndent()
                }

                AlertDialog.Builder(this)
                    .setTitle("Eventos del $fechaSeleccionada")
                    .setMessage(detalles)
                    .setPositiveButton("Cerrar", null)
                    .show()
            } else {
                Toast.makeText(this, "No hay eventos para esta fecha", Toast.LENGTH_SHORT).show()
            }
        }

        btnFiltradoCliente.setOnClickListener {
            startActivity(Intent(this, CalendarioFiltradoClienteAdmin::class.java))
        }

        btnFiltradoFecha.setOnClickListener {
            startActivity(Intent(this, CalendarioFiltradoFechaAdmin::class.java))
        }

        btnRegresar.setOnClickListener {
            finish()
        }

    }

    override fun onResume() {
        super.onResume()
        val actual = ++solicitud
        cargado = false
        eventosNube = emptyList()
        marcarFechasConEventos()
        CalendarioNube.cargar(this, true, { eventos ->
            if (actual == solicitud) {
                eventosNube = eventos
                cargado = true
                marcarFechasConEventos()
            }
        }, {
            if (actual == solicitud) Toast.makeText(this, "No se pudo consultar el calendario en la nube", Toast.LENGTH_LONG).show()
        })
    }

    private fun marcarFechasConEventos() {
        fechasConEventos.clear()
        for (evento in eventosNube) {
            try {
                val fecha = CalendarioNube.fecha(evento.fecha) ?: continue
                fechasConEventos.add(
                    CalendarDay.from(
                        fecha.year,
                        fecha.monthValue,
                        fecha.dayOfMonth
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        calendarView.removeDecorators()
        calendarView.addDecorator(EventDecorator(Color.RED, fechasConEventos.toHashSet()))
    }
}