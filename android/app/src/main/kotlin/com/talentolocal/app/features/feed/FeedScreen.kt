package com.talentolocal.app.features.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.talentolocal.app.AppContainer
import com.talentolocal.app.core.ui.EstadoVacio
import com.talentolocal.app.core.ui.MensajeError
import com.talentolocal.app.core.ui.PantallaCargando
import com.talentolocal.app.core.ui.PostCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    container: AppContainer,
    onAbrirPublicacion: (Long) -> Unit,
    onAbrirAutor: (Long) -> Unit,
    onCrearPublicacion: () -> Unit
) {
    val viewModel: FeedViewModel = viewModel(
        factory = FeedViewModel.fabrica(container.postRepository, container.events)
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("TalentoLocal", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Comparte lo que aprendes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargarInicial() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Actualizar feed")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        when {
            estado.cargando && estado.publicaciones.isEmpty() -> {
                PantallaCargando(Modifier.padding(padding))
            }

            estado.publicaciones.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        EstadoVacio(
                            titulo = "Aún no hay publicaciones",
                            mensaje = "Sé la primera persona en compartir un recurso educativo."
                        )
                        Button(onClick = onCrearPublicacion) {
                            Text("Crear publicación")
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (estado.error != null) {
                        item {
                            MensajeError(
                                mensaje = estado.error!!,
                                onReintentar = {
                                    viewModel.limpiarError()
                                    viewModel.cargarInicial()
                                }
                            )
                        }
                    }
                    items(estado.publicaciones, key = { it.id }) { publicacion ->
                        PostCard(
                            publicacion = publicacion,
                            onAbrir = { onAbrirPublicacion(publicacion.id) },
                            onMeGusta = { viewModel.alternarMeGusta(publicacion.id) },
                            onGuardar = { viewModel.alternarGuardado(publicacion.id) },
                            onAutor = { onAbrirAutor(publicacion.autor.id) }
                        )
                    }
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                estado.cargandoMas -> CircularProgressIndicator(
                                    modifier = Modifier.height(28.dp),
                                    strokeWidth = 2.dp
                                )
                                !estado.ultima -> Button(onClick = viewModel::cargarMas) {
                                    Text("Cargar más publicaciones")
                                }
                                else -> Text(
                                    "Has llegado al final del feed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
