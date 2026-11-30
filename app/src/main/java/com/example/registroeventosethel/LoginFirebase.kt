package com.example.registroeventosethel

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

abstract class LoginFirebase : AppCompatActivity() {
    protected abstract val rolEsperado: String
    private val auth by lazy { FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth.signOut()
        getSharedPreferences("sesion", MODE_PRIVATE).edit().clear().apply()
        getSharedPreferences("sesion_admin", MODE_PRIVATE).edit().clear().apply()
        setContentView(R.layout.activity_iniciar_sesion)
        val correo = findViewById<EditText>(R.id.txtUserNameIS)
        val clave = findViewById<EditText>(R.id.txtContraseñaIS)
        val aceptar = findViewById<Button>(R.id.btnAceptarIS)
        findViewById<TextInputLayout>(R.id.tilUserNameIS).hint = "Correo electrónico"
        correo.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        findViewById<CheckBox>(R.id.chkMantenerSesion).visibility = View.GONE
        findViewById<Button>(R.id.btnRegresarIS).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvOlvidasteContrasena).setOnClickListener {
            startActivity(Intent(this, RecuperarContrasena::class.java))
        }
        aceptar.setOnClickListener {
            val email = correo.text.toString().trim()
            val password = clave.text.toString()
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches() || password.isBlank()) {
                mensaje("Ingresa un correo válido y tu contraseña")
                return@setOnClickListener
            }
            aceptar.isEnabled = false
            auth.signInWithEmailAndPassword(email, password).addOnCompleteListener login@{ tarea ->
                val uid = tarea.resultOrNullUid()
                if (isFinishing || isDestroyed) {
                    if (uid != null && auth.currentUser?.uid == uid) auth.signOut()
                    return@login
                }
                if (uid == null) {
                    auth.signOut()
                    aceptar.isEnabled = true
                    mensaje("No se pudo iniciar sesión. Revisa tus datos y conexión.")
                    return@login
                }
                FirebaseFirestore.getInstance().collection("miembros_app").document(uid)
                    .get(Source.SERVER).addOnCompleteListener permisos@{ permiso ->
                        if (isFinishing || isDestroyed) {
                            if (auth.currentUser?.uid == uid) auth.signOut()
                            return@permisos
                        }
                        val doc = if (permiso.isSuccessful) permiso.result else null
                        if (auth.currentUser?.uid != uid || doc == null || doc.getBoolean("activo") != true || doc.getString("rol") != rolEsperado) {
                            auth.signOut()
                            aceptar.isEnabled = true
                            mensaje("Acceso no autorizado o no se pudo consultar el permiso")
                            return@permisos
                        }
                        val destino = if (rolEsperado == "admin") PPAdmin::class.java else BienvenidaActivity::class.java
                        val rol = if (rolEsperado == "admin") "Administrador" else "Colaborador"
                        val siguiente = Intent(this, destino)
                        siguiente.putExtra("usuario", email)
                        siguiente.putExtra("rol", rol)
                        siguiente.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(siguiente)
                        finish()
                    }
            }
        }
    }
    private fun com.google.android.gms.tasks.Task<com.google.firebase.auth.AuthResult>.resultOrNullUid(): String? =
        if (isSuccessful) result?.user?.uid else null
    private fun mensaje(texto: String) = Toast.makeText(this, texto, Toast.LENGTH_LONG).show()
}