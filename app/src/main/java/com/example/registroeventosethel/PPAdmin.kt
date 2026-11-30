package com.example.registroeventosethel

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class PPAdmin : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser == null) {
            val salida = Intent(this, TipoUsuario::class.java)
            salida.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(salida)
            finish()
            return
        }
        setContentView(R.layout.activity_pp_admin)

        val imbRegProvPP = findViewById<ImageButton>(R.id.imbRegProvPP)
        val imbRegEventPP = findViewById<ImageButton>(R.id.imbRegEventPP)
        val imbListProvPP = findViewById<ImageButton>(R.id.imbListProvPP)
        val imbListEventPP = findViewById<ImageButton>(R.id.imbListEventPP)
        val imbCalendarioPP = findViewById<ImageButton>(R.id.imbCalendarioPP)
        val btnCerrarSesion = findViewById<MaterialButton>(R.id.btnCerrarSesionAdmin)
        val imbReportesAdmin = findViewById<ImageButton>(R.id.imbReportesAdm)

        imbRegProvPP.setOnClickListener{
            val siguiente = Intent(this, RegistroProveedorAdmin::class.java)
            startActivity(siguiente)
        }
        imbRegEventPP.setOnClickListener{
            val siguiente = Intent(this, RegistroEventoAdmin::class.java)
            startActivity(siguiente)
        }
        imbListProvPP.setOnClickListener{
            val siguiente = Intent(this, ListaProveedoresAdmin::class.java)
            startActivity(siguiente)
        }
        imbListEventPP.setOnClickListener{
            val siguiente = Intent(this, ListaEventosAdmin::class.java)
            startActivity(siguiente)
        }
        imbCalendarioPP.setOnClickListener{
            val siguiente = Intent(this, CalendarioAdmin::class.java)
            startActivity(siguiente)
        }

        imbReportesAdmin.setOnClickListener{
            val reportes = Intent(this, AdminDashboard::class.java)
            startActivity(reportes)
        }
        btnCerrarSesion.setOnClickListener {
                com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
            val i = Intent(this, TipoUsuario::class.java)
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(i)
        }




    }
}