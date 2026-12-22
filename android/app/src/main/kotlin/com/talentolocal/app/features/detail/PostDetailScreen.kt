package com.talentolocal.app.features.detail

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.talentolocal.app.AppContainer
import com.talentolocal.app.core.network.Comentario
import com.talentolocal.app.core.network.PublicacionDetalle
import com.talentolocal.app.core.network.TipoContenidoOpciones
import com.talentolocal.app.core.ui.Avatar
import com.talentolocal.app.core.ui.MensajeError
import com.talentolocal.app.core.ui.PantallaCargando
import com.talentolocal.app.core.ui.Pildora
import com.talentolocal.app.core.ui.fechaLegible

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    container: AppContainer,
    postId: Long,
    onVolver: () -> Unit,
    onEditar: (Long) -> Unit,
    onAbrirAutor: (Long) -> Unit
) {
    val viewModel: PostDetailViewModel = viewModel(
        factory = PostDetailViewModel.fabrica(
            container.postRepository,
            container.commentRepository,
            container.sessionManager,
            container.events
        )
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var confirmarEliminar by remember { mutableStateOf(false) }

    LaunchedEffect(postId) { viewModel.cargar(postId) }
    LaunchedEffect(estado.publicacionEliminada) {
        if (estado.publicacionEliminada) onVolver()
    }

    val esAutor = estado.publicacion?.autor?.id == container.sessionManager.usuarioId

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publicación") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (esAutor && estado.publicacion != null) {
                        IconButton(onClick = { onEditar(postId) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar publicación")
                        }
                        IconButton(onClick = { confirmarEliminar = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Eliminar publicación")
                        }
                    }
                }
            )
        }
    ) { padding ->
        when {
            estado.cargando -> PantallaCargando(Modifier.padding(padding))
            estado.publicacion == null -> {
                Box(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                    MensajeError(
                        mensaje = estado.error ?: "No se pudo cargar la publicación",
                        onReintentar = { viewModel.cargar(postId) }
                    )
                }
            }
            else -> {
                val publicacion = estado.publicacion!!
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (estado.error != null) {
                        item { MensajeError(estado.error!!) }
                    }
                    item {
                        EncabezadoPublicacion(publicacion, onAbrirAutor)
                    }
                    item {
                        SelectionContainer {
                            Text(
                                publicacion.contenido,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                    if (!publicacion.enlaceExterno.isNullOrBlank()) {
                        item {
                            val uriHandler = LocalUriHandler.current
                            OutlinedButton(
                                onClick = {
                                    runCatching { uriHandler.openUri(publicacion.enlaceExterno) }
                                }
                            ) {
                                Icon(Icons.Rounded.Link, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Abrir recurso externo")
                            }
                        }
                    }
                    if (publicacion.etiquetas.isNotEmpty()) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                publicacion.etiquetas.forEach { etiqueta ->
                                    Pildora("#${etiqueta.nombre}")
                                }
                            }
                        }
                    }
                    item {
                        FilaInteracciones(
                            publicacion = publicacion,
                            onMeGusta = viewModel::alternarMeGusta,
                            onGuardar = viewModel::alternarGuardado
                        )
                    }
                    item {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    item {
                        Text(
                            "Comentarios (${publicacion.cantidadComentarios})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = estado.textoComentario,
                                onValueChange = viewModel::cambiarTextoComentario,
                                placeholder = { Text("Escribe un comentario…") },
                                modifier = Modifier.weight(1f),
                                maxLines = 3,
                                isError = estado.errorComentario != null
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = viewModel::comentar,
                                enabled = !estado.enviandoComentario
                            ) {
                                if (estado.enviandoComentario) {
                                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "Enviar comentario",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        if (estado.errorComentario != null) {
                            Text(
                                estado.errorComentario!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    if (estado.comentarios.isEmpty()) {
                        item {
                            Text(
                                "Todavía no hay comentarios. Inicia la conversación.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        items(estado.comentarios, key = { it.id }) { comentario ->
                            TarjetaComentario(
                                comentario = comentario,
                                onEliminar = { viewModel.eliminarComentario(comentario.id) }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }
        }
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar publicación") },
            text = { Text("La publicación dejará de ser visible en la comunidad. Esta acción no se puede deshacer desde la app.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarEliminar = false
                        viewModel.eliminarPublicacion()
                    }
                ) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun EncabezadoPublicacion(
    publicacion: PublicacionDetalle,
    onAbrirAutor: (Long) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAbrirAutor(publicacion.autor.id) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(publicacion.autor.nombre, publicacion.autor.fotoUrl, 46.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(publicacion.autor.nombre, fontWeight = FontWeight.SemiBold)
                Text(
                    "${fechaLegible(publicacion.fechaPublicacion)} · ${publicacion.autor.institucion ?: "Comunidad TalentoLocal"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pildora(publicacion.categoria.nombre)
            Pildora(
                TipoContenidoOpciones.etiqueta(publicacion.tipoContenido),
                colorFondo = MaterialTheme.colorScheme.secondaryContainer,
                colorTexto = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            publicacion.titulo,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            publicacion.descripcion,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!publicacion.imagenUrl.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            AsyncImage(
                model = publicacion.imagenUrl,
                contentDescription = "Imagen de portada",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun FilaInteracciones(
    publicacion: PublicacionDetalle,
    onMeGusta: () -> Unit,
    onGuardar: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMeGusta) {
                Icon(
                    if (publicacion.meGusta) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Me gusta",
                    tint = if (publicacion.meGusta) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(publicacion.cantidadMeGusta.toString())
            Spacer(Modifier.width(10.dp))
            Icon(
                Icons.Rounded.ChatBubbleOutline,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
            Text(publicacion.cantidadComentarios.toString())
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onGuardar) {
                Icon(
                    if (publicacion.guardado) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Guardar",
                    tint = if (publicacion.guardado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TarjetaComentario(
    comentario: Comentario,
    onEliminar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Avatar(comentario.autor.nombre, comentario.autor.fotoUrl, 34.dp)
        Spacer(Modifier.width(10.dp))
        Surface(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 0.dp
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        comentario.autor.nombre,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        fechaLegible(comentario.fechaCreacion),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.weight(1f))
                    if (comentario.puedeEliminar) {
                        IconButton(onClick = onEliminar, modifier = Modifier.size(30.dp)) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Eliminar comentario",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(comentario.contenido, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
