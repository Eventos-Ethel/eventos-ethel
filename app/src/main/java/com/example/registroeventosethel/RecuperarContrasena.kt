package com.example.registroeventosethel

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RecuperarContrasena : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Toast.makeText(
            this,
            "Recuperacion temporalmente deshabilitada",
            Toast.LENGTH_LONG
        ).show()

        finish()
    }
}