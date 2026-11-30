package com.example.registroeventosethel

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class TipoUsuario : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseAuth.getInstance().signOut()
        setContentView(R.layout.activity_tipo_usuario)
        findViewById<ImageView>(R.id.imageView2).setOnClickListener {
            startActivity(Intent(this, ISAdmin::class.java))
        }
        findViewById<ImageView>(R.id.imageView3).setOnClickListener {
            startActivity(Intent(this, IniciarSesion::class.java))
        }
    }
}