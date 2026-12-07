
package com.example.holamundo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Inicio(
    tareas: List<Tarea>,
    filtro: String,
    cambiarFiltro: (String) -> Unit,
    orden: String,
    cambiarOrden: (String) -> Unit,
    alSeleccionarTarea: (Tarea) -> Unit,
    alCambiarFavorita: (Tarea) -> Unit,
    modifier: Modifier = Modifier,
    esInvitado: Boolean = false,
    alCambiarSesion: () -> Unit = {}
) {

    var menuAbierto by remember {
        mutableStateOf(false)
    }

    val tareasFiltradas = tareas.filter { tarea ->
        when (filtro) {
            "Pendientes" -> tarea.estado == "Pendiente"
            "Completadas" -> tarea.estado == "Completado"
            else -> true
        }
    }

    val tareasOrdenadas = when (orden) {

        "Prioridad" -> tareasFiltradas.sortedBy {
            when (it.prioridad) {
                "Alta" -> 1
                "Media" -> 2
                else -> 3
            }
        }

        "Fecha más reciente" -> tareasFiltradas.sortedWith(
            compareByDescending<Tarea> {
                it.fechaOrden
            }.thenByDescending {
                it.hora.ifBlank { "00:00" }
            }
        )

        "Fecha menos reciente" -> tareasFiltradas.sortedWith(
            compareBy<Tarea> {
                it.fechaOrden
            }.thenBy {
                it.hora.ifBlank { "00:00" }
            }
        )

        "Nombre A-Z" -> tareasFiltradas.sortedBy {
            it.nombre.lowercase()
        }

        "Nombre Z-A" -> tareasFiltradas.sortedByDescending {
            it.nombre.lowercase()
        }

        "Favoritas" -> tareasFiltradas.filter {
            it.favorita
        }

        else -> tareasFiltradas
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F6FC))
            .padding(20.dp)
    ) {

        // ENCABEZADO DE TASKILY Y SESIÓN

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_main_nobg),
                contentDescription = "Logo de Taskily",
                modifier = Modifier.size(42.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "Taskily",
                fontSize = 28.sp,
                color = Color(0xFF29243A)
            )

            Spacer(modifier = Modifier.weight(1f))

            TextButton(
                onClick = alCambiarSesion,
                contentPadding = PaddingValues(
                    horizontal = 4.dp,
                    vertical = 6.dp
                )
            ) {
                Text(
                    text = if (esInvitado) {
                        "Iniciar sesión"
                    } else {
                        "Cerrar sesión"
                    },
                    fontSize = 12.sp,
                    color = Color(0xFF7650DF)
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // FILTROS SUPERIORES

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF0EEF5))
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            listOf(
                "Todas",
                "Pendientes",
                "Completadas"
            ).forEach { opcion ->

                val cantidad = when (opcion) {
                    "Pendientes" -> tareas.count {
                        it.estado == "Pendiente"
                    }

                    "Completadas" -> tareas.count {
                        it.estado == "Completado"
                    }

                    else -> tareas.size
                }

                val seleccionado = filtro == opcion

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (seleccionado) {
                                Color.White
                            } else {
                                Color.Transparent
                            }
                        )
                        .clickable {
                            cambiarFiltro(opcion)
                        }
                        .padding(
                            horizontal = 2.dp,
                            vertical = 12.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$opcion $cantidad",
                        fontSize = 11.sp,
                        color = if (seleccionado) {
                            Color(0xFF754CE6)
                        } else {
                            Color(0xFF777287)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // ORDENAMIENTO

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Tus tareas",
                fontSize = 15.sp,
                color = Color(0xFF29243A)
            )

            Box {

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .clickable {
                            menuAbierto = true
                        }
                        .padding(
                            horizontal = 12.dp,
                            vertical = 9.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "☷",
                        fontSize = 15.sp,
                        color = Color(0xFF754CE6)
                    )

                    Spacer(modifier = Modifier.width(7.dp))

                    Text(
                        text = orden,
                        fontSize = 12.sp,
                        color = Color(0xFF754CE6)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "▼",
                        fontSize = 10.sp,
                        color = Color(0xFF754CE6)
                    )
                }

                DropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = {
                        menuAbierto = false
                    },
                    containerColor = Color.White
                ) {

                    listOf(
                        "Prioridad",
                        "Fecha más reciente",
                        "Fecha menos reciente",
                        "Nombre A-Z",
                        "Nombre Z-A",
                        "Favoritas"
                    ).forEach { opcion ->

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (opcion == "Favoritas") {
                                        "★ Favoritas"
                                    } else {
                                        opcion
                                    },
                                    color = if (opcion == "Favoritas") {
                                        Color(0xFF754CE6)
                                    } else {
                                        Color(0xFF29243A)
                                    }
                                )
                            },
                            onClick = {
                                cambiarOrden(opcion)
                                menuAbierto = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        // LISTA DE TAREAS

        if (tareasOrdenadas.isEmpty()) {

            Text(
                text = if (orden == "Favoritas") {
                    "Todavía no tienes tareas favoritas."
                } else {
                    "No hay tareas en esta categoría."
                },
                fontSize = 14.sp,
                color = Color(0xFF777287)
            )

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {

                items(
                    items = tareasOrdenadas,
                    key = { it.id }
                ) { tarea ->

                    TarjetaTarea(
                        tarea = tarea,
                        alHacerClic = {
                            alSeleccionarTarea(tarea)
                        },
                        alCambiarFavorita = {
                            alCambiarFavorita(tarea)
                        },
                        mostrarFavorita = true
                    )
                }
            }
        }
    }
}
