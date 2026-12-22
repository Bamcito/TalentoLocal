package com.talentolocal.app

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.talentolocal.app.core.navigation.TalentoLocalApp
import com.talentolocal.app.core.ui.TalentoLocalTheme

class MainActivity : ComponentActivity() {

    private val solicitarRedLocal =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* El error de red se muestra en pantalla si se rechaza. */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        solicitarPermisoRedLocal()
        val container = (application as TalentoLocalApplication).container
        setContent {
            TalentoLocalTheme {
                TalentoLocalApp(container)
            }
        }
    }

    /**
     * Android 16+ bloquea el acceso a direcciones de red local (como 10.0.2.2 en el emulador)
     * si la app no tiene ACCESS_LOCAL_NETWORK. Se solicita al abrir la aplicación.
     */
    private fun solicitarPermisoRedLocal() {
        if (Build.VERSION.SDK_INT < 36) return
        val permiso = "android.permission.ACCESS_LOCAL_NETWORK"
        if (ContextCompat.checkSelfPermission(this, permiso) != PackageManager.PERMISSION_GRANTED) {
            solicitarRedLocal.launch(permiso)
        }
    }
}
