package com.example.registroeventosethel
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
class ListaProveedoresAdmin : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CatalogoNube.lista(this)
    }
}
