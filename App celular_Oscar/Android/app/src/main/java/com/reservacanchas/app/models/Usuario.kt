
package com.reservacanchas.app.models

data class Usuario(
    val idUsuario: Int,
    val tipoUsuario: String,
    val codigoUsuario: String?,
    val nombreCompleto: String,
    val correo: String,
    val telefono: String?,
    val activo: Boolean,
    val contrasena: String? = null
)
