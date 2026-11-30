package com.example.registroeventosethel
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
class ServicioEvento : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CatalogoNube.seleccionar(this) {
            startActivity(android.content.Intent(this, PantallaPrincipal::class.java).apply {
                flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("usuario", com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email ?: "")
                putExtra("rol", "Colaborador")
            })
            finish()
        }
    }
}
