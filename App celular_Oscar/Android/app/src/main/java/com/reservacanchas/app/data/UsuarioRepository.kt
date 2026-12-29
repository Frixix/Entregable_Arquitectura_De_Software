package com.reservacanchas.app.data

import android.util.Log
import com.reservacanchas.app.models.Usuario
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Callable
import java.util.concurrent.Executors

object UsuarioRepository {

    const val BASE_URL =
        "http://192.168.1.6/ACA%20ARQUITECTURA%20DE%20SOFTWARE/Entregable_Arquitectura_De_Software/App_web/api/"

    private val executor = Executors.newSingleThreadExecutor()
    private var usuarioActual: Usuario? = null

    fun obtenerUsuariosPrueba(): List<Usuario> {
        return usuarioActual?.let { listOf(it) } ?: emptyList()
    }

    fun obtenerUsuarioPrueba(): Usuario {
        return usuarioActual ?: Usuario(
            idUsuario = 0,
            tipoUsuario = "USUARIO",
            codigoUsuario = null,
            nombreCompleto = "Invitado",
            correo = "",
            telefono = null,
            activo = true,
            contrasena = ""
        )
    }

    fun buscarPorCorreo(correo: String): Usuario? {
        return if (usuarioActual?.correo.equals(correo.trim(), ignoreCase = true)) {
            usuarioActual
        } else {
            null
        }
    }

    fun validarAcceso(correo: String, contrasena: String): Usuario? {
        return try {
            executor.submit(Callable<Usuario?> {
                val payload = JSONObject().apply {
                    put("correo", correo.trim())
                    put("contrasena", contrasena)
                }
                val response = postJson("${BASE_URL}login.php", payload) ?: return@Callable null
                if (!response.optBoolean("ok", false)) return@Callable null

                val u = response.getJSONObject("usuario")
                val usuario = Usuario(
                    idUsuario = u.getInt("id_usuario"),
                    tipoUsuario = u.optString("tipo_usuario", "USUARIO"),
                    codigoUsuario = if (u.isNull("codigo_usuario")) null else u.optString("codigo_usuario"),
                    nombreCompleto = u.optString("nombre_completo", ""),
                    correo = u.optString("correo", correo.trim()),
                    telefono = if (u.isNull("telefono")) null else u.optString("telefono"),
                    activo = true,
                    contrasena = ""
                )
                usuarioActual = usuario
                usuario
            }).get()
        } catch (e: Exception) {
            Log.e("SIRCD_API", "Error en validarAcceso: ${e.message}", e)
            null
        }
    }

    fun registrarUsuario(
        nombre: String,
        correo: String,
        telefono: String,
        contrasena: String
    ): Usuario? {
        return try {
            executor.submit(Callable<Usuario?> {
                val payload = JSONObject().apply {
                    put("nombre_completo", nombre.trim())
                    put("correo", correo.trim())
                    put("telefono", telefono.trim())
                    put("contrasena", contrasena)
                }
                val response = postJson("${BASE_URL}registro.php", payload) ?: return@Callable null
                if (!response.optBoolean("ok", false)) return@Callable null

                val idNuevo = response.optInt("id_usuario", 0)
                val usuario = Usuario(
                    idUsuario = idNuevo,
                    tipoUsuario = "USUARIO",
                    codigoUsuario = "USR-${idNuevo.toString().padStart(6, '0')}",
                    nombreCompleto = nombre.trim(),
                    correo = correo.trim(),
                    telefono = telefono.trim().ifEmpty { null },
                    activo = true,
                    contrasena = ""
                )
                usuarioActual = usuario
                usuario
            }).get()
        } catch (e: Exception) {
            Log.e("SIRCD_API", "Error en registrarUsuario: ${e.message}", e)
            null
        }
    }

    internal fun getJson(urlStr: String): JSONObject? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            Log.d("SIRCD_API", "GET $urlStr -> HTTP $code")
            JSONObject(text)
        } catch (e: Exception) {
            Log.e("SIRCD_API", "ERROR GET $urlStr: ${e.message}", e)
            null
        } finally {
            conn.disconnect()
        }
    }

    internal fun postJson(urlStr: String, body: JSONObject): JSONObject? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8000
            readTimeout = 8000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }
        return try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            Log.d("SIRCD_API", "POST $urlStr -> HTTP $code | $text")
            JSONObject(text)
        } catch (e: Exception) {
            Log.e("SIRCD_API", "ERROR POST $urlStr: ${e.message}", e)
            null
        } finally {
            conn.disconnect()
        }
    }
}