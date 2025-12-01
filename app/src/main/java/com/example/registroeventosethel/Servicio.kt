package com.example.registroeventosethel

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Servicio(
    var id: Long = 0L,
    var codigo: String = "",
    var nombre: String = "",
    var tipo: String = "",
    var costo: Double = 0.0,
    var idProveedor: Long = 0L
): Parcelable