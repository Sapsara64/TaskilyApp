
package com.example.holamundo

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class Tarea(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val estado: String,
    val prioridad: String,
    val fechaOrden: String,
    val categoria: String,
    val hora: String = "",
    val horaRecordatorio: String = "09:00",
    val recordatorioActivo: Boolean = true,
    val favorita: Boolean = false,
    val cloudId: String = java.util.UUID.randomUUID().toString()
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val solicitarPermiso = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            solicitarPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        crearCanalNotificaciones(this)

        setContent {

            var mostrarSplash by remember {
                mutableStateOf(true)
            }

            var sesionIniciada by remember {
                mutableStateOf(
                    FirebaseAuth.getInstance().currentUser != null
                )
            }

            var modoInvitado by remember {
                mutableStateOf(false)
            }

            var iniciandoSesion by remember {
                mutableStateOf(false)
            }

            var cargandoTareas by remember {
                mutableStateOf(false)
            }

            var sincronizacionLista by remember {
                mutableStateOf(false)
            }

            // Tareas del invitado que deben fusionarse al iniciar sesión.
            var tareasInvitadoParaFusion by remember {
                mutableStateOf<List<Tarea>>(emptyList())
            }

            val scope = rememberCoroutineScope()

            val tareas = remember {
                mutableStateListOf<Tarea>()
            }

            var pantalla by remember {
                mutableStateOf("Inicio")
            }

            var filtro by remember {
                mutableStateOf("Todas")
            }

            var orden by remember {
                mutableStateOf("Fecha menos reciente")
            }

            var siguienteId by remember {
                mutableIntStateOf(1)
            }

            var tareaSeleccionada by remember {
                mutableStateOf<Tarea?>(null)
            }

            var tareaEditar by remember {
                mutableStateOf<Tarea?>(null)
            }

            val usuario = FirebaseAuth.getInstance().currentUser

            // Guardar una tarea en Firestore.
            // En modo invitado solo se guarda localmente.
            fun guardarEnNube(tarea: Tarea) {
                if (modoInvitado) return

                val uid = FirebaseAuth.getInstance().currentUser?.uid
                    ?: return

                scope.launch {
                    try {
                        guardarTareaFirestore(uid, tarea)
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            "No se pudo sincronizar: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

            LaunchedEffect(Unit) {
                delay(1800)
                mostrarSplash = false
            }

            // Cargar y fusionar las tareas al iniciar sesión.
            LaunchedEffect(usuario?.uid) {

                if (usuario != null) {
                    modoInvitado = false
                    cargandoTareas = true
                    sincronizacionLista = false

                    try {
                        // Tareas locales de la cuenta.
                        val tareasLocalesCuenta =
                            cargarTareas(this@MainActivity)

                        // Tareas que se crearon como invitado.
                        // También se leen del archivo por seguridad.
                        val tareasInvitadoGuardadas =
                            if (tareasInvitadoParaFusion.isNotEmpty()) {
                                tareasInvitadoParaFusion
                            } else {
                                emptyList()
                            }

                        val tareasInvitadoArchivo =
                            if (tareasInvitadoGuardadas.isEmpty()) {
                                emptyList()
                            } else {
                                cargarTareasInvitado(this@MainActivity)
                            }

                        // Combinar las listas sin repetir cloudId.
                        val tareasParaSubir = (
                                tareasLocalesCuenta +
                                        tareasInvitadoGuardadas +
                                        tareasInvitadoArchivo
                                ).distinctBy { it.cloudId }

                        // Esta función conserva las tareas de Firebase
                        // y sube las tareas locales que falten.
                        val tareasSincronizadas =
                            sincronizarTareasFirestore(
                                uid = usuario.uid,
                                tareasLocales = tareasParaSubir
                            )

                        // Mostrar todas las tareas combinadas.
                        tareas.clear()
                        tareas.addAll(tareasSincronizadas)

                        siguienteId =
                            (tareas.maxOfOrNull { it.id } ?: 0) + 1

                        // Guardar la lista completa en el almacenamiento
                        // local de la cuenta.
                        guardarTareas(
                            this@MainActivity,
                            tareas.toList()
                        )

                        // La fusión terminó correctamente.
                        // Ahora sí se pueden limpiar las tareas de invitado.
                        if (tareasInvitadoGuardadas.isNotEmpty()) {
                            guardarTareasInvitado(
                                this@MainActivity,
                                emptyList()
                            )

                            tareasInvitadoParaFusion = emptyList()
                        }

                        // Programar los recordatorios.
                        tareas.forEach { tarea ->
                            programarRecordatorio(
                                this@MainActivity,
                                tarea
                            )
                        }

                        sincronizacionLista = true

                        Toast.makeText(
                            this@MainActivity,
                            "Tus tareas se sincronizaron correctamente",
                            Toast.LENGTH_SHORT
                        ).show()

                    } catch (e: Exception) {
                        // Si falla, no se borran las tareas de invitado.
                        sincronizacionLista = false

                        Toast.makeText(
                            this@MainActivity,
                            "Error al sincronizar: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    cargandoTareas = false
                }
            }

            // Guardar automáticamente según el modo activo.
            LaunchedEffect(
                tareas.toList(),
                sincronizacionLista,
                modoInvitado
            ) {
                if (sincronizacionLista) {
                    if (modoInvitado) {
                        guardarTareasInvitado(
                            this@MainActivity,
                            tareas.toList()
                        )
                    } else {
                        guardarTareas(
                            this@MainActivity,
                            tareas.toList()
                        )
                    }
                }
            }

            if (mostrarSplash) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF7F6FC)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_nobg),
                        contentDescription = "Logo de Taskily",
                        modifier = Modifier.size(220.dp)
                    )
                }

            } else if (!sesionIniciada && !modoInvitado) {

                LoginScreen(
                    cargando = iniciandoSesion,

                    alIniciarSesion = {
                        if (!iniciandoSesion) {
                            iniciandoSesion = true

                            scope.launch {
                                try {
                                    iniciarSesionConGoogle(this@MainActivity)

                                    val usuarioActual =
                                        FirebaseAuth.getInstance().currentUser

                                    sesionIniciada = usuarioActual != null

                                    if (sesionIniciada) {
                                        modoInvitado = false

                                        Toast.makeText(
                                            this@MainActivity,
                                            "¡Bienvenido a Taskily!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }

                                } catch (e: Exception) {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "No se pudo iniciar sesión: ${e.localizedMessage}",
                                        Toast.LENGTH_LONG
                                    ).show()

                                } finally {
                                    iniciandoSesion = false
                                }
                            }
                        }
                    },

                    // Entrar como invitado.
                    alContinuarSinCuenta = {
                        if (!iniciandoSesion) {
                            modoInvitado = true
                            sesionIniciada = false

                            tareasInvitadoParaFusion = emptyList()

                            tareas.clear()

                            val tareasInvitado =
                                cargarTareasInvitado(this@MainActivity)

                            tareas.addAll(tareasInvitado)

                            siguienteId =
                                (tareas.maxOfOrNull { it.id } ?: 0) + 1

                            pantalla = "Inicio"
                            filtro = "Todas"
                            orden = "Fecha menos reciente"

                            sincronizacionLista = true

                            Toast.makeText(
                                this@MainActivity,
                                "Estás usando Taskily sin cuenta",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )

            } else if (cargandoTareas) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF7F6FC)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = Color(0xFF7650DF)
                    )
                }

            } else if (!sincronizacionLista) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF7F6FC)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Text(
                        text = "No se pudieron cargar tus tareas. Comprueba tu conexión e inténtalo de nuevo.",
                        color = Color(0xFF29243A)
                    )
                }

            } else {

                Scaffold(
                    bottomBar = {
                        MenuInferior(
                            pantallaSeleccionada = pantalla,
                            cambiarPantalla = {
                                pantalla = it

                                if (it != "Agregar") {
                                    tareaEditar = null
                                }
                            }
                        )
                    }
                ) { padding ->

                    when (pantalla) {

                        "Inicio" -> {
                            Inicio(
                                tareas = tareas,
                                filtro = filtro,
                                cambiarFiltro = { filtro = it },
                                orden = orden,
                                cambiarOrden = { orden = it },

                                alSeleccionarTarea = {
                                    tareaSeleccionada = it
                                },

                                alCambiarFavorita = { tarea ->
                                    val indice = tareas.indexOfFirst {
                                        it.id == tarea.id
                                    }

                                    if (indice != -1) {
                                        val actualizada = tareas[indice].copy(
                                            favorita = !tareas[indice].favorita
                                        )

                                        tareas[indice] = actualizada
                                        guardarEnNube(actualizada)
                                    }
                                },

                                modifier = Modifier.padding(padding),

                                esInvitado = modoInvitado,

                                // Botón de iniciar sesión o cerrar sesión.
                                alCambiarSesion = {

                                    if (modoInvitado) {

                                        // Guardar una copia de las tareas
                                        // antes de salir del modo invitado.
                                        tareasInvitadoParaFusion = tareas.toList()

                                        guardarTareasInvitado(
                                            this@MainActivity,
                                            tareasInvitadoParaFusion
                                        )

                                        modoInvitado = false
                                        sesionIniciada = false
                                        sincronizacionLista = false

                                        tareas.clear()

                                        pantalla = "Inicio"

                                        Toast.makeText(
                                            this@MainActivity,
                                            "Inicia sesión para guardar tus tareas en tu cuenta",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                    } else {

                                        // Cerrar sesión de Firebase.
                                        FirebaseAuth.getInstance().signOut()

                                        sesionIniciada = false
                                        modoInvitado = false
                                        sincronizacionLista = false
                                        cargandoTareas = false

                                        tareas.clear()
                                        tareaSeleccionada = null
                                        tareaEditar = null

                                        tareasInvitadoParaFusion = emptyList()

                                        pantalla = "Inicio"
                                        filtro = "Todas"

                                        Toast.makeText(
                                            this@MainActivity,
                                            "Sesión cerrada correctamente",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                        }

                        "Agregar" -> {
                            NuevaTarea(
                                tareaEditar = tareaEditar,

                                guardarTarea = {
                                        nombre,
                                        descripcion,
                                        prioridad,
                                        fecha,
                                        categoria,
                                        hora,
                                        horaRecordatorio,
                                        recordatorioActivo ->

                                    val tareaExistente = tareaEditar

                                    if (tareaExistente == null) {

                                        val nuevaTarea = Tarea(
                                            id = siguienteId++,
                                            nombre = nombre,
                                            descripcion = descripcion,
                                            estado = "Pendiente",
                                            prioridad = prioridad,
                                            fechaOrden = fecha,
                                            categoria = categoria,
                                            hora = hora,
                                            horaRecordatorio = horaRecordatorio,
                                            recordatorioActivo = recordatorioActivo
                                        )

                                        tareas.add(nuevaTarea)
                                        guardarEnNube(nuevaTarea)

                                        programarRecordatorio(
                                            this@MainActivity,
                                            nuevaTarea
                                        )

                                    } else {

                                        val indice = tareas.indexOfFirst {
                                            it.id == tareaExistente.id
                                        }

                                        if (indice != -1) {
                                            val tareaActualizada =
                                                tareaExistente.copy(
                                                    nombre = nombre,
                                                    descripcion = descripcion,
                                                    prioridad = prioridad,
                                                    fechaOrden = fecha,
                                                    categoria = categoria,
                                                    hora = hora,
                                                    horaRecordatorio = horaRecordatorio,
                                                    recordatorioActivo = recordatorioActivo
                                                )

                                            tareas[indice] = tareaActualizada
                                            guardarEnNube(tareaActualizada)

                                            programarRecordatorio(
                                                this@MainActivity,
                                                tareaActualizada
                                            )
                                        }
                                    }

                                    tareaEditar = null
                                    pantalla = "Inicio"
                                },

                                modifier = Modifier.padding(padding)
                            )
                        }

                        "Calendario" -> {
                            Calendario(
                                tareas = tareas,
                                modifier = Modifier.padding(padding)
                            )
                        }
                    }

                    tareaSeleccionada?.let { tarea ->

                        DetalleTarea(
                            tarea = tarea,

                            cerrar = {
                                tareaSeleccionada = null
                            },

                            completar = {
                                val indice = tareas.indexOfFirst {
                                    it.id == tarea.id
                                }

                                if (indice != -1) {
                                    val estadoNuevo =
                                        if (tareas[indice].estado == "Completado") {
                                            "Pendiente"
                                        } else {
                                            "Completado"
                                        }

                                    val tareaActualizada = tareas[indice].copy(
                                        estado = estadoNuevo
                                    )

                                    tareas[indice] = tareaActualizada
                                    guardarEnNube(tareaActualizada)

                                    if (estadoNuevo == "Completado") {
                                        cancelarRecordatorio(
                                            this@MainActivity,
                                            tarea.id
                                        )
                                    } else {
                                        programarRecordatorio(
                                            this@MainActivity,
                                            tareaActualizada
                                        )
                                    }
                                }

                                tareaSeleccionada = null
                            },

                            eliminar = {
                                if (modoInvitado) {

                                    tareas.removeAll {
                                        it.cloudId == tarea.cloudId
                                    }

                                    cancelarRecordatorio(
                                        this@MainActivity,
                                        tarea.id
                                    )

                                    tareaSeleccionada = null

                                } else {

                                    val uid =
                                        FirebaseAuth.getInstance().currentUser?.uid

                                    if (uid != null) {
                                        scope.launch {
                                            try {
                                                eliminarTareaFirestore(
                                                    uid,
                                                    tarea.cloudId
                                                )

                                                tareas.removeAll {
                                                    it.cloudId == tarea.cloudId
                                                }

                                                cancelarRecordatorio(
                                                    this@MainActivity,
                                                    tarea.id
                                                )

                                                tareaSeleccionada = null

                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "No se pudo eliminar de la nube: ${e.localizedMessage}",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                    }
                                }
                            },

                            editar = {
                                tareaEditar = tarea
                                tareaSeleccionada = null
                                pantalla = "Agregar"
                            }
                        )
                    }
                }
            }
        }
    }
}
