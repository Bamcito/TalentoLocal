import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Collections

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Detecta las IPv4 locales del PC para que el mismo APK sirva en el emulador
// y en un celular físico conectado a la misma red.
fun detectarIpsLan(): List<String> {
    val adaptadoresVirtuales = listOf(
        "vmware", "virtualbox", "radmin", "tailscale", "vethernet",
        "hyper-v", "docker", "wsl", "loopback", "bluetooth"
    )
    return runCatching {
        Collections.list(NetworkInterface.getNetworkInterfaces())
            .asSequence()
            .filter { runCatching { it.isUp && !it.isLoopback }.getOrDefault(false) }
            .filterNot { adaptador ->
                val nombre = (adaptador.displayName.orEmpty() + " " + adaptador.name.orEmpty()).lowercase()
                adaptadoresVirtuales.any { nombre.contains(it) }
            }
            .flatMap { Collections.list(it.inetAddresses).asSequence() }
            .filterIsInstance<Inet4Address>()
            .filter { it.isSiteLocalAddress }
            .mapNotNull { it.hostAddress }
            .distinct()
            .sortedBy {
                when {
                    it.startsWith("192.168.") -> 0
                    it.startsWith("10.") -> 1
                    else -> 2
                }
            }
            .toList()
    }.getOrDefault(emptyList())
}

val apiBaseUrlOverride = (project.findProperty("API_BASE_URL") as String?)?.takeIf { it.isNotBlank() }
val apiBaseUrls = buildList {
    apiBaseUrlOverride?.let { add(it) }
    detectarIpsLan().forEach { add("http://$it:8080/api/v1/") }
    add("http://10.0.2.2:8080/api/v1/")   // emulador Android
    add("http://127.0.0.1:8080/api/v1/")  // adb reverse
}.distinct()
val apiBaseUrl = apiBaseUrls.first()

android {
    namespace = "com.talentolocal.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.talentolocal.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
        buildConfigField("String", "API_BASE_URLS", "\"${apiBaseUrls.joinToString(",")}\"")
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
