package com.talentolocal.app.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.talentolocal.app.AppContainer
import com.talentolocal.app.core.session.SessionState
import com.talentolocal.app.core.ui.VerdeProfundo
import com.talentolocal.app.core.ui.VerdeTalento
import com.talentolocal.app.features.auth.AuthNavHost
import com.talentolocal.app.features.detail.PostDetailScreen
import com.talentolocal.app.features.editor.EditorScreen
import com.talentolocal.app.features.feed.FeedScreen
import com.talentolocal.app.features.profile.EditProfileScreen
import com.talentolocal.app.features.profile.ProfileScreen
import com.talentolocal.app.features.saved.SavedScreen
import com.talentolocal.app.features.search.SearchScreen
import com.talentolocal.app.features.settings.SettingsScreen
import kotlinx.coroutines.launch

private object Rutas {
    const val FEED = "inicio"
    const val EXPLORAR = "explorar"
    const val CREAR = "crear"
    const val GUARDADOS = "guardados"
    const val PERFIL = "perfil"
    const val DETALLE = "post/{postId}"
    const val EDITAR = "editar/{postId}"
    const val USUARIO = "usuario/{usuarioId}"
    const val EDITAR_PERFIL = "editar-perfil"
    const val CONFIGURACION = "configuracion"

    fun detalle(id: Long) = "post/$id"
    fun editar(id: Long) = "editar/$id"
    fun usuario(id: Long) = "usuario/$id"
}

private data class ItemNavegacion(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
)

@Composable
fun TalentoLocalApp(container: AppContainer) {
    val estadoSesion by container.sessionManager.estado.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        container.sessionManager.inicializar()
    }

    when (val estado = estadoSesion) {
        SessionState.Cargando -> PantallaSplash()
        SessionState.SinSesion -> AuthNavHost(container)
        is SessionState.ConSesion -> MainNavHost(container, estado)
    }
}

@Composable
private fun PantallaSplash() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VerdeProfundo),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White.copy(alpha = 0.14f)) {
                Icon(
                    Icons.Rounded.AutoStories,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(20.dp).size(56.dp)
                )
            }
            Text(
                "TalentoLocal",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 20.dp)
            )
            Text(
                "Conocimiento que se comparte",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.padding(top = 4.dp)
            )
            CircularProgressIndicator(
                modifier = Modifier.padding(top = 28.dp).size(28.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        }
    }
}

@Composable
private fun MainNavHost(container: AppContainer, sesion: SessionState.ConSesion) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route

    val items = listOf(
        ItemNavegacion(Rutas.FEED, "Inicio", Icons.Rounded.Home),
        ItemNavegacion(Rutas.EXPLORAR, "Explorar", Icons.Rounded.Search),
        ItemNavegacion(Rutas.CREAR, "Publicar", Icons.Rounded.AddCircle),
        ItemNavegacion(Rutas.GUARDADOS, "Guardados", Icons.Rounded.Bookmark),
        ItemNavegacion(Rutas.PERFIL, "Perfil", Icons.Rounded.Person)
    )
    val mostrarBarra = rutaActual in setOf(Rutas.FEED, Rutas.EXPLORAR, Rutas.GUARDADOS, Rutas.PERFIL)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // Las pantallas internas manejan sus propios insets (TopAppBar/Scaffold).
        // Evita aplicar dos veces el inset de la barra de estado.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    items.forEach { item ->
                        NavigationBarItem(
                            selected = rutaActual == item.ruta,
                            onClick = {
                                if (item.ruta == Rutas.CREAR) {
                                    navController.navigate(Rutas.CREAR)
                                } else {
                                    navController.navigate(item.ruta) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(item.icono, contentDescription = item.etiqueta) },
                            label = { Text(item.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.FEED,
            modifier = Modifier.padding(padding)
        ) {
            composable(Rutas.FEED) {
                FeedScreen(
                    container = container,
                    onAbrirPublicacion = { navController.navigate(Rutas.detalle(it)) },
                    onAbrirAutor = { navController.navigate(Rutas.usuario(it)) },
                    onCrearPublicacion = { navController.navigate(Rutas.CREAR) }
                )
            }
            composable(Rutas.EXPLORAR) {
                SearchScreen(
                    container = container,
                    onAbrirPublicacion = { navController.navigate(Rutas.detalle(it)) },
                    onAbrirAutor = { navController.navigate(Rutas.usuario(it)) }
                )
            }
            composable(Rutas.GUARDADOS) {
                SavedScreen(
                    container = container,
                    onAbrirPublicacion = { navController.navigate(Rutas.detalle(it)) },
                    onAbrirAutor = { navController.navigate(Rutas.usuario(it)) }
                )
            }
            composable(Rutas.PERFIL) {
                ProfileScreen(
                    container = container,
                    usuarioId = null,
                    onEditarPerfil = { navController.navigate(Rutas.EDITAR_PERFIL) },
                    onAbrirConfiguracion = { navController.navigate(Rutas.CONFIGURACION) },
                    onAbrirPublicacion = { navController.navigate(Rutas.detalle(it)) },
                    onAbrirAutor = { navController.navigate(Rutas.usuario(it)) }
                )
            }
            composable(Rutas.CREAR) {
                EditorScreen(
                    container = container,
                    postId = null,
                    onVolver = { navController.popBackStack() },
                    onGuardado = { id ->
                        navController.navigate(Rutas.detalle(id)) {
                            popUpTo(Rutas.CREAR) { inclusive = true }
                        }
                    }
                )
            }
            composable(
                route = Rutas.DETALLE,
                arguments = listOf(navArgument("postId") { type = NavType.LongType })
            ) { entry ->
                val postId = entry.arguments?.getLong("postId") ?: return@composable
                PostDetailScreen(
                    container = container,
                    postId = postId,
                    onVolver = { navController.popBackStack() },
                    onEditar = { navController.navigate(Rutas.editar(it)) },
                    onAbrirAutor = { navController.navigate(Rutas.usuario(it)) }
                )
            }
            composable(
                route = Rutas.EDITAR,
                arguments = listOf(navArgument("postId") { type = NavType.LongType })
            ) { entry ->
                val postId = entry.arguments?.getLong("postId") ?: return@composable
                EditorScreen(
                    container = container,
                    postId = postId,
                    onVolver = { navController.popBackStack() },
                    onGuardado = { navController.popBackStack() }
                )
            }
            composable(
                route = Rutas.USUARIO,
                arguments = listOf(navArgument("usuarioId") { type = NavType.LongType })
            ) { entry ->
                val usuarioId = entry.arguments?.getLong("usuarioId") ?: return@composable
                ProfileScreen(
                    container = container,
                    usuarioId = usuarioId,
                    onEditarPerfil = { navController.navigate(Rutas.EDITAR_PERFIL) },
                    onAbrirConfiguracion = { navController.navigate(Rutas.CONFIGURACION) },
                    onAbrirPublicacion = { navController.navigate(Rutas.detalle(it)) },
                    onAbrirAutor = { navController.navigate(Rutas.usuario(it)) }
                )
            }
            composable(Rutas.EDITAR_PERFIL) {
                EditProfileScreen(
                    container = container,
                    onVolver = { navController.popBackStack() }
                )
            }
            composable(Rutas.CONFIGURACION) {
                SettingsScreen(
                    container = container,
                    onVolver = { navController.popBackStack() },
                    onCerrarSesion = {
                        scope.launch { container.sessionManager.cerrarSesion() }
                    }
                )
            }
        }
    }
}
