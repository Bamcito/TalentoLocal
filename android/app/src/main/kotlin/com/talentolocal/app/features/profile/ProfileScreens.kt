package com.talentolocal.app.features.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.talentolocal.app.AppContainer
import com.talentolocal.app.core.ui.Avatar
import com.talentolocal.app.core.ui.EstadoVacio
import com.talentolocal.app.core.ui.MensajeError
import com.talentolocal.app.core.ui.PantallaCargando
import com.talentolocal.app.core.ui.Pildora
import com.talentolocal.app.core.ui.PostCard
import com.talentolocal.app.core.ui.fechaLegible

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    container: AppContainer,
    usuarioId: Long?,
    onEditarPerfil: () -> Unit,
    onAbrirConfiguracion: () -> Unit,
    onAbrirPublicacion: (Long) -> Unit,
    onAbrirAutor: (Long) -> Unit
) {
    val viewModel: ProfileViewModel = viewModel(
        key = "perfil-${usuarioId ?: "propio"}",
        factory = ProfileViewModel.fabrica(
            container.userRepository,
            container.postRepository,
            container.events
        )
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val esPropio = usuarioId == null

    LaunchedEffect(usuarioId) { viewModel.cargar(usuarioId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esPropio) "Mi perfil" else "Perfil") },
                actions = {
                    IconButton(onClick = { viewModel.cargar(usuarioId) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Actualizar perfil")
                    }
                    if (esPropio) {
                        IconButton(onClick = onEditarPerfil) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar perfil")
                        }
                        IconButton(onClick = onAbrirConfiguracion) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Configuración")
                        }
                    }
                }
            )
        }
    ) { padding ->
        when {
            estado.cargando -> PantallaCargando(Modifier.padding(padding))
            estado.perfil == null -> {
                Box(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                    MensajeError(
                        estado.error ?: "No se pudo cargar el perfil",
                        onReintentar = { viewModel.cargar(usuarioId) }
                    )
                }
            }
            else -> {
                val perfil = estado.perfil!!
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (estado.error != null) {
                        item { MensajeError(estado.error!!) }
                    }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Avatar(perfil.nombre, perfil.fotoUrl, 88.dp)
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    perfil.nombre,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                if (perfil.correo != null) {
                                    Text(
                                        perfil.correo,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!perfil.biografia.isNullOrBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        perfil.biografia,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Pildora("${estado.publicaciones.size} publicaciones")
                                    if (perfil.rol == "ADMINISTRADOR") {
                                        Pildora(
                                            "Administrador",
                                            colorFondo = MaterialTheme.colorScheme.secondaryContainer,
                                            colorTexto = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(Modifier.height(12.dp))
                                if (!perfil.institucion.isNullOrBlank()) {
                                    DatoPerfil(Icons.Rounded.School, perfil.institucion)
                                }
                                if (!perfil.carrera.isNullOrBlank()) {
                                    DatoPerfil(Icons.Rounded.Apartment, perfil.carrera)
                                }
                                if (!perfil.ciudad.isNullOrBlank()) {
                                    DatoPerfil(Icons.Rounded.LocationOn, perfil.ciudad)
                                }
                                if (!perfil.fechaRegistro.isNullOrBlank()) {
                                    DatoPerfil(
                                        Icons.Rounded.CalendarMonth,
                                        "Miembro desde ${fechaLegible(perfil.fechaRegistro)}"
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            if (esPropio) "Mis publicaciones" else "Publicaciones",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    if (estado.publicaciones.isEmpty()) {
                        item {
                            EstadoVacio(
                                titulo = "Sin publicaciones todavía",
                                mensaje = if (esPropio) {
                                    "Comparte tu primer trabajo o apunte educativo."
                                } else {
                                    "Este usuario aún no ha compartido contenido."
                                }
                            )
                        }
                    } else {
                        items(estado.publicaciones, key = { it.id }) { publicacion ->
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

@Composable
private fun DatoPerfil(icono: ImageVector, texto: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icono,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(8.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    container: AppContainer,
    onVolver: () -> Unit
) {
    val viewModel: EditProfileViewModel = viewModel(
        factory = EditProfileViewModel.fabrica(
            container.userRepository,
            container.sessionManager,
            container.events
        )
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.cargar() }
    LaunchedEffect(estado.guardado) {
        if (estado.guardado) {
            viewModel.consumirGuardado()
            onVolver()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar perfil") },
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
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Avatar(estado.nombre.ifBlank { "Usuario" }, estado.fotoUrl.ifBlank { null }, 80.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Así te verá la comunidad",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(20.dp))
                if (estado.error != null) {
                    MensajeError(estado.error!!)
                    Spacer(Modifier.height(14.dp))
                }
                OutlinedTextField(
                    value = estado.nombre,
                    onValueChange = viewModel::cambiarNombre,
                    label = { Text("Nombre *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.correo,
                    onValueChange = viewModel::cambiarCorreo,
                    label = { Text("Correo *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.biografia,
                    onValueChange = viewModel::cambiarBiografia,
                    label = { Text("Biografía") },
                    supportingText = { Text("${estado.biografia.length}/500") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.institucion,
                    onValueChange = viewModel::cambiarInstitucion,
                    label = { Text("Institución educativa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.carrera,
                    onValueChange = viewModel::cambiarCarrera,
                    label = { Text("Carrera o área de conocimiento") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.ciudad,
                    onValueChange = viewModel::cambiarCiudad,
                    label = { Text("Ciudad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = estado.fotoUrl,
                    onValueChange = viewModel::cambiarFotoUrl,
                    label = { Text("URL de fotografía de perfil") },
                    placeholder = { Text("https://…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = viewModel::guardar,
                    enabled = !estado.guardando,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (estado.guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Guardar cambios")
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
