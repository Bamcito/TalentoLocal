package com.talentolocal.app.features.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.talentolocal.app.AppContainer
import com.talentolocal.app.core.network.TipoContenidoOpciones
import com.talentolocal.app.core.ui.EstadoVacio
import com.talentolocal.app.core.ui.MensajeError
import com.talentolocal.app.core.ui.PostCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    container: AppContainer,
    onAbrirPublicacion: (Long) -> Unit,
    onAbrirAutor: (Long) -> Unit
) {
    val viewModel: SearchViewModel = viewModel(
        factory = SearchViewModel.fabrica(container.postRepository, container.catalogRepository)
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var menuTipoAbierto by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Explorar") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = estado.consulta,
                    onValueChange = viewModel::cambiarConsulta,
                    placeholder = { Text("Buscar por título o contenido…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (estado.consulta.isNotEmpty()) {
                            IconButton(onClick = { viewModel.cambiarConsulta("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = estado.categoriaId == null,
                            onClick = { viewModel.cambiarCategoria(null) },
                            label = { Text("Todas") }
                        )
                    }
                    items(estado.categorias, key = { it.id }) { categoria ->
                        FilterChip(
                            selected = estado.categoriaId == categoria.id,
                            onClick = { viewModel.cambiarCategoria(categoria.id) },
                            label = { Text(categoria.nombre) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        OutlinedButton(onClick = { menuTipoAbierto = true }) {
                            Icon(Icons.Rounded.FilterList, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                estado.tipo?.let { TipoContenidoOpciones.etiqueta(it) } ?: "Todo tipo"
                            )
                        }
                        DropdownMenu(
                            expanded = menuTipoAbierto,
                            onDismissRequest = { menuTipoAbierto = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Todo tipo") },
                                onClick = {
                                    menuTipoAbierto = false
                                    viewModel.cambiarTipo(null)
                                }
                            )
                            TipoContenidoOpciones.valores.forEach { tipo ->
                                DropdownMenuItem(
                                    text = { Text(TipoContenidoOpciones.etiqueta(tipo)) },
                                    onClick = {
                                        menuTipoAbierto = false
                                        viewModel.cambiarTipo(tipo)
                                    }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    if (estado.consulta.isNotBlank() || estado.categoriaId != null || estado.tipo != null) {
                        IconButton(onClick = viewModel::limpiarFiltros) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar filtros")
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (estado.cargando) "Buscando…"
                    else "${estado.resultados.size} resultado(s)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (estado.error != null) {
                MensajeError(
                    mensaje = estado.error!!,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    onReintentar = viewModel::buscar
                )
            }

            when {
                estado.cargando && estado.resultados.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                estado.resultados.isEmpty() -> {
                    EstadoVacio(
                        titulo = "Sin resultados",
                        mensaje = "Prueba con otras palabras o cambia los filtros.",
                        icono = Icons.Rounded.Search
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(estado.resultados, key = { it.id }) { publicacion ->
                            PostCard(
                                publicacion = publicacion,
                                onAbrir = { onAbrirPublicacion(publicacion.id) },
                                onMeGusta = { viewModel.alternarMeGusta(publicacion.id) },
                                onGuardar = { viewModel.alternarGuardado(publicacion.id) },
                                onAutor = { onAbrirAutor(publicacion.autor.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
