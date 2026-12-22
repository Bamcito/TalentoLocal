package com.talentolocal.app.features.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Refresh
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
fun SavedScreen(
    container: AppContainer,
    onAbrirPublicacion: (Long) -> Unit,
    onAbrirAutor: (Long) -> Unit
) {
    val viewModel: SavedViewModel = viewModel(
        factory = SavedViewModel.fabrica(container.postRepository, container.events)
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    androidx.compose.foundation.layout.Column {
                        Text("Guardados")
                        Text(
                            "Tu biblioteca personal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargar() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Actualizar guardados")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        when {
            estado.cargando && estado.publicaciones.isEmpty() -> PantallaCargando(Modifier.padding(padding))
            estado.publicaciones.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    EstadoVacio(
                        titulo = "Aún no guardas publicaciones",
                        mensaje = "Usa el ícono de marcador en cualquier publicación para encontrarla aquí.",
                        icono = Icons.Rounded.Bookmark
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (estado.error != null) {
                        item { MensajeError(estado.error!!, onReintentar = { viewModel.cargar() }) }
                    }
                    items(estado.publicaciones, key = { it.id }) { publicacion ->
                        PostCard(
                            publicacion = publicacion,
                            onAbrir = { onAbrirPublicacion(publicacion.id) },
                            onMeGusta = { viewModel.alternarMeGusta(publicacion.id) },
                            onGuardar = { viewModel.quitarGuardada(publicacion.id) },
                            onAutor = { onAbrirAutor(publicacion.autor.id) }
                        )
                    }
                }
            }
        }
    }
}
