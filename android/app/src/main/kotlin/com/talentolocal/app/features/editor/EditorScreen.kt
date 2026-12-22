package com.talentolocal.app.features.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.talentolocal.app.core.ui.MensajeError
import com.talentolocal.app.core.ui.PantallaCargando

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    container: AppContainer,
    postId: Long?,
    onVolver: () -> Unit,
    onGuardado: (Long) -> Unit
) {
    val viewModel: EditorViewModel = viewModel(
        key = "editor-${postId ?: "nuevo"}",
        factory = EditorViewModel.fabrica(container.postRepository, container.catalogRepository)
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var menuCategoriaAbierto by remember { mutableStateOf(false) }
    var menuTipoAbierto by remember { mutableStateOf(false) }

    LaunchedEffect(postId) { viewModel.cargar(postId) }
    LaunchedEffect(estado.publicacionGuardadaId) {
        estado.publicacionGuardadaId?.let {
            viewModel.consumirExito()
            onGuardado(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (postId == null) "Nueva publicación" else "Editar publicación") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (estado.cargando) {
            PantallaCargando(Modifier.padding(padding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    "Comparte un recurso que ayude a otros a aprender.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                if (estado.error != null) {
                    MensajeError(estado.error!!)
                    Spacer(Modifier.height(14.dp))
                }
                OutlinedTextField(
                    value = estado.titulo,
                    onValueChange = viewModel::cambiarTitulo,
                    label = { Text("Título *") },
                    placeholder = { Text("Ej. Guía práctica de recursividad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.descripcion,
                    onValueChange = viewModel::cambiarDescripcion,
                    label = { Text("Descripción breve *") },
                    supportingText = { Text("${estado.descripcion.length}/500") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.contenido,
                    onValueChange = viewModel::cambiarContenido,
                    label = { Text("Contenido principal *") },
                    placeholder = { Text("Escribe tu explicación, apuntes o desarrollo del tema…") },
                    minLines = 8,
                    maxLines = 20,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { menuCategoriaAbierto = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                estado.categorias.firstOrNull { it.id == estado.categoriaId }?.nombre
                                    ?: "Categoría *",
                                modifier = Modifier.weight(1f),
                                maxLines = 1
                            )
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = menuCategoriaAbierto,
                            onDismissRequest = { menuCategoriaAbierto = false }
                        ) {
                            estado.categorias.forEach { categoria ->
                                DropdownMenuItem(
                                    text = { Text(categoria.nombre) },
                                    onClick = {
                                        viewModel.cambiarCategoria(categoria.id)
                                        menuCategoriaAbierto = false
                                    }
                                )
                            }
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { menuTipoAbierto = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                TipoContenidoOpciones.etiqueta(estado.tipoContenido),
                                modifier = Modifier.weight(1f),
                                maxLines = 1
                            )
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = menuTipoAbierto,
                            onDismissRequest = { menuTipoAbierto = false }
                        ) {
                            TipoContenidoOpciones.valores.forEach { tipo ->
                                DropdownMenuItem(
                                    text = { Text(TipoContenidoOpciones.etiqueta(tipo)) },
                                    onClick = {
                                        viewModel.cambiarTipo(tipo)
                                        menuTipoAbierto = false
                                    }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.etiquetas,
                    onValueChange = viewModel::cambiarEtiquetas,
                    label = { Text("Etiquetas") },
                    placeholder = { Text("java, algoritmos, estudio") },
                    supportingText = { Text("Sepáralas con comas. Máximo 8.") },
                    leadingIcon = { Icon(Icons.Rounded.LocalOffer, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.imagenUrl,
                    onValueChange = viewModel::cambiarImagenUrl,
                    label = { Text("URL de imagen de portada (opcional)") },
                    placeholder = { Text("https://…") },
                    leadingIcon = { Icon(Icons.Rounded.Image, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.enlaceExterno,
                    onValueChange = viewModel::cambiarEnlaceExterno,
                    label = { Text("Enlace al recurso (opcional)") },
                    placeholder = { Text("https://…") },
                    leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = { viewModel.guardar(postId) },
                    enabled = !estado.guardando,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (estado.guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.width(20.dp).height(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(if (postId == null) "Publicar" else "Guardar cambios")
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
