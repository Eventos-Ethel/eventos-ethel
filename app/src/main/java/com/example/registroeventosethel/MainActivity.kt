package com.example.registroeventosethel

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.registroeventosethel.firebase.FirestoreCounter
import com.example.registroeventosethel.firebase.FirestoreProveedores
import com.jhonboop.eventosethel.FirestoreHelper

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnInicioSesion = findViewById<Button>(R.id.btnInicioSesion)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)

        btnInicioSesion.setOnClickListener{
            val siguiente =Intent(this, IniciarSesion::class.java)
            startActivity(siguiente)
        }
        btnRegistrar.setOnClickListener{
            val siguiente = Intent(this, RegistrarUsuario::class.java)
            startActivity(siguiente)
        }

        FirestoreProveedores(this).escucharCambios()
        com.example.registroeventosethel.firebase.FirestoreManager(this).escucharServicios()
        com.example.registroeventosethel.firebase.FirestoreManager(this).escucharEventos()
        FirestoreHelper.init(this)
        FirestoreCounter.inicializarContadorServicios()
    }
}