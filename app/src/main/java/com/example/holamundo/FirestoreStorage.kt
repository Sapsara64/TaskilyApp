
package com.example.holamundo

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

private val db = FirebaseFirestore.getInstance()

private fun coleccionTareas(uid: String) =
    db.collection("usuarios")
        .document(uid)
        .collection("tareas")

private fun tareaAMapa(tarea: Tarea): Map<String, Any> = mapOf(
    "nombre" to tarea.nombre,
    "descripcion" to tarea.descripcion,
    "estado" to tarea.estado,
    "prioridad" to tarea.prioridad,
    "fechaOrden" to tarea.fechaOrden,
    "categoria" to tarea.categoria,
    "hora" to tarea.hora,
    "horaRecordatorio" to tarea.horaRecordatorio,
    "recordatorioActivo" to tarea.recordatorioActivo,
    "favorita" to tarea.favorita
)

private fun documentoATarea(
    id: Int,
    cloudId: String,
    datos: Map<String, Any>
): Tarea {
    return Tarea(
        id = id,
        cloudId = cloudId,
        nombre = datos["nombre"] as? String ?: "",
        descripcion = datos["descripcion"] as? String ?: "",
        estado = datos["estado"] as? String ?: "Pendiente",
        prioridad = datos["prioridad"] as? String ?: "Media",
        fechaOrden = datos["fechaOrden"] as? String ?: "",
        categoria = datos["categoria"] as? String ?: "Otros",
        hora = datos["hora"] as? String ?: "",
        horaRecordatorio = datos["horaRecordatorio"] as? String ?: "09:00",
        recordatorioActivo = datos["recordatorioActivo"] as? Boolean ?: true,
        favorita = datos["favorita"] as? Boolean ?: false
    )
}

/**
 * Fusiona las tareas locales con las tareas de Firestore.
 *
 * - Conserva las tareas que ya existen en Firebase.
 * - Sube las tareas locales que todavía no están en Firebase.
 * - Evita duplicados utilizando cloudId.
 * - No elimina tareas de la nube.
 * - Devuelve la lista completa.
 */
suspend fun sincronizarTareasFirestore(
    uid: String,
    tareasLocales: List<Tarea>
): List<Tarea> {

    val coleccion = coleccionTareas(uid)

    // Consultar las tareas existentes en Firebase.
    val documentosIniciales = coleccion.get().await()

    val cloudIdsExistentes = documentosIniciales.documents
        .map { it.id }
        .toMutableSet()

    // Eliminar posibles duplicados locales por cloudId.
    val tareasLocalesUnicas = tareasLocales.distinctBy {
        it.cloudId
    }

    // Identificar las tareas locales que todavía no existen en Firebase.
    val tareasNuevas = tareasLocalesUnicas.filter { tarea ->
        tarea.cloudId !in cloudIdsExistentes
    }

    // Subir las tareas que faltan.
    // Firestore permite un máximo de 500 operaciones por lote.
    tareasNuevas.chunked(450).forEach { grupo ->

        val lote = db.batch()

        grupo.forEach { tarea ->
            val referencia = coleccion.document(tarea.cloudId)

            lote.set(
                referencia,
                tareaAMapa(tarea)
            )
        }

        lote.commit().await()
    }

    // Consultar nuevamente todas las tareas.
    val documentosActualizados = coleccion.get().await()

    return documentosActualizados.documents.mapIndexedNotNull {
            indice, documento ->

        val datos = documento.data
            ?: return@mapIndexedNotNull null

        documentoATarea(
            id = indice + 1,
            cloudId = documento.id,
            datos = datos
        )
    }
}

suspend fun guardarTareaFirestore(
    uid: String,
    tarea: Tarea
) {
    coleccionTareas(uid)
        .document(tarea.cloudId)
        .set(tareaAMapa(tarea))
        .await()
}

suspend fun eliminarTareaFirestore(
    uid: String,
    cloudId: String
) {
    coleccionTareas(uid)
        .document(cloudId)
        .delete()
        .await()
}
