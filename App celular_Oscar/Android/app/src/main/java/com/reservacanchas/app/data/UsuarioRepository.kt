



package com.reservacanchas.app.data

import com.reservacanchas.app.models.Usuario

object UsuarioRepository {

    private val usuarios = mutableListOf(

        Usuario(
            idUsuario = 1,
            tipoUsuario = "ADMINISTRADOR",
            codigoUsuario = "ADM-001",
            nombreCompleto = "Administrador General",
            correo = "admin@sircd.local",
            telefono = null,
            activo = true,
            contrasena = "123456"
        ),

        Usuario(
            idUsuario = 2,
            tipoUsuario = "USUARIO",
            codigoUsuario = "USR-202601",
            nombreCompleto = "Laura Sofia Martinez",
            correo = "laura.martinez@sircd.local",
            telefono = "3002223344",
            activo = true,
            contrasena = "123456"
        ),

        Usuario(
            idUsuario = 3,
            tipoUsuario = "USUARIO",
            codigoUsuario = "USR-202602",
            nombreCompleto = "Mateo Andres Rojas",
            correo = "mateo.rojas@sircd.local",
            telefono = null,
            activo = true,
            contrasena = "123456"
        ),

        Usuario(
            idUsuario = 4,
            tipoUsuario = "EXTERNO",
            codigoUsuario = null,
            nombreCompleto = "Carlos Eduardo Velez",
            correo = "carlos.velez@correo.com",
            telefono = null,
            activo = true,
            contrasena = "123456"
        )
    )

    fun obtenerUsuariosPrueba(): List<Usuario> {
        return usuarios.toList()
    }

    fun obtenerUsuarioPrueba(): Usuario {
        return usuarios[1]
    }

    fun buscarPorCorreo(correo: String): Usuario? {
        return usuarios.find {
            it.correo.equals(correo.trim(), ignoreCase = true)
        }
    }

    // VALIDAR INICIO DE SESIÓN

    fun validarAcceso(
        correo: String,
        contrasena: String
    ): Usuario? {

        return usuarios.find {
            it.correo.equals(correo.trim(), ignoreCase = true) &&
                    it.contrasena == contrasena &&
                    it.activo
        }
    }

    // REGISTRAR NUEVO USUARIO

    fun registrarUsuario(
        nombre: String,
        correo: String,
        telefono: String,
        contrasena: String
    ): Usuario? {

        if (buscarPorCorreo(correo) != null) {
            return null
        }

        val nuevoId =
            (usuarios.maxOfOrNull { it.idUsuario } ?: 0) + 1

        val nuevoUsuario = Usuario(
            idUsuario = nuevoId,
            tipoUsuario = "USUARIO",
            codigoUsuario = "USR-${nuevoId.toString().padStart(6, '0')}",
            nombreCompleto = nombre.trim(),
            correo = correo.trim(),
            telefono = telefono.trim(),
            activo = true,
            contrasena = contrasena
        )

        usuarios.add(nuevoUsuario)

        return nuevoUsuario
    }
}
