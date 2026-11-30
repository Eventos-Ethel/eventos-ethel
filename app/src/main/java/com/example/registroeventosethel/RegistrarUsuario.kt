package com.example.registroeventosethel

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegistrarUsuario : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Toast.makeText(this, "Solicita una cuenta al administrador", Toast.LENGTH_LONG).show()
        finish()
    }
}