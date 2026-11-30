package com.example.registroeventosethel

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class RecuperarContrasena : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recuperar_contrasena)
        findViewById<EditText>(R.id.etNombreUsuario).visibility = View.GONE
        val correo = findViewById<EditText>(R.id.etCorreoElectronico)
        val boton = findViewById<Button>(R.id.btnRecuperar)
        boton.text = "Restablecer contraseña"
        boton.setOnClickListener {
            val email = correo.text.toString().trim()
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Ingresa un correo válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            boton.isEnabled = false
            FirebaseAuth.getInstance().sendPasswordResetEmail(email).addOnCompleteListener(this) {
                boton.isEnabled = true
                Toast.makeText(this, "Si la cuenta existe y la solicitud se procesó, recibirás un correo. Revisa también spam.", Toast.LENGTH_LONG).show()
            }
        }
    }
}