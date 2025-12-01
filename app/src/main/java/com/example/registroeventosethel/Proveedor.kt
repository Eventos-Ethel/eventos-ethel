package com.example.registroeventosethel

import java.io.Serializable

data class Proveedor(
    var id: Long = 0L,
    var codigo: String = "",
    var tipo: String = "",
    var nombre: String = "",
    var direccion: String = "",
    var provincia: String = "",
    var distrito: String = "",
    var telefono: String = "",
    var correo: String = "",
    var precio: Double = 0.0,

    var firestoreId: String = "" // ← NUEVO
) : Serializable

