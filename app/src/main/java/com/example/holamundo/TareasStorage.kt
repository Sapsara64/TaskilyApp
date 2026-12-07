
package com.example.holamundo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

private const val ARCHIVO_TAREAS = "tareas.json"
private const val ARCHIVO_TAREAS_INVITADO = "tareas_invitado.json"

private fun guardarEnArchivo(
    context: Context,
    tareas: List<Tarea>,
    nombreArchivo: String
) {
    val jsonArray = JSONArray()

    tareas.forEach { tarea ->
        val objeto = JSONObject().apply {
            put("id", tarea.id)
            put("nombre", tarea.nombre)
            put("descripcion", tarea.descripcion)
            put("estado", tarea.estado)
            put("prioridad", tarea.prioridad)
            put("fechaOrden", tarea.fechaOrden)
            put("categoria", tarea.categoria)
            put("hora", tarea.hora)
            put("horaRecordatorio", tarea.horaRecordatorio)
            put("recordatorioActivo", tarea.recordatorioActivo)
            put("favorita", tarea.favorita)
            put("cloudId", tarea.cloudId)
        }

        jsonArray.put(objeto)
    }

    val archivo = File(context.filesDir, nombreArchivo)
    archivo.writeText(jsonArray.toString(4))
}

private fun cargarDesdeArchivo(
    context: Context,
    nombreArchivo: String
): List<Tarea> {
    val archivo = File(context.filesDir, nombreArchivo)

    if (!archivo.exists()) return emptyList()

    return try {
        val jsonArray = JSONArray(archivo.readText())

        List(jsonArray.length()) { indice ->
            val objeto = jsonArray.getJSONObject(indice)

            Tarea(
                id = objeto.getInt("id"),
                nombre = objeto.getString("nombre"),
                descripcion = objeto.optString("descripcion", ""),
                estado = objeto.optString("estado", "Pendiente"),
                prioridad = objeto.optString("prioridad", "Media"),
                fechaOrden = objeto.optString("fechaOrden", ""),
                categoria = objeto.optString("categoria", "Otros"),
                hora = objeto.optString("hora", ""),
                horaRecordatorio = objeto.optString("horaRecordatorio", "09:00"),
                recordatorioActivo = objeto.optBoolean("recordatorioActivo", true),
                favorita = objeto.optBoolean("favorita", false),
                cloudId = objeto.optString(
                    "cloudId",
                    UUID.randomUUID().toString()
                )
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}

// Almacenamiento local de usuarios con Google.
fun guardarTareas(context: Context, tareas: List<Tarea>) {
    guardarEnArchivo(context, tareas, ARCHIVO_TAREAS)
}

fun cargarTareas(context: Context): List<Tarea> {
    return cargarDesdeArchivo(context, ARCHIVO_TAREAS)
}

// Almacenamiento independiente para invitados.
fun guardarTareasInvitado(context: Context, tareas: List<Tarea>) {
    guardarEnArchivo(context, tareas, ARCHIVO_TAREAS_INVITADO)
}

fun cargarTareasInvitado(context: Context): List<Tarea> {
    return cargarDesdeArchivo(context, ARCHIVO_TAREAS_INVITADO)
}
