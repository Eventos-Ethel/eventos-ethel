package com.example.registroeventosethel

import java.io.Serializable

data class Evento(
    var id: Long = 0L,
    var nombreCliente: String = "",
    var fecha: String = "", // formato dd/MM/yyyy
    var hora: String = "",
    var precio: Double = 0.0,
    var celular: String = "",
    var invitados: Int = 0,
    var ubicacion: String = "",
    var tipo: String = "",
    var descripcion: String = "",
    var dni: String = ""
): Serializable