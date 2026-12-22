package com.talentolocal.app.core.network

import com.talentolocal.app.BuildConfig
import com.talentolocal.app.core.session.SessionManager
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

class ApiException(
    message: String,
    val codigo: Int = 0,
    val erroresCampo: Map<String, String>? = null
) : Exception(message)

class AuthInterceptor(private val sessionManager: SessionManager) : okhttp3.Interceptor {
    override fun intercept(chain: okhttp3.Interceptor.Chain): okhttp3.Response {
        val token = sessionManager.token
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}

object ApiClient {
    private val candidatos: List<HttpUrl> by lazy {
        BuildConfig.API_BASE_URLS
            .split(',')
            .mapNotNull { runCatching { it.trim().toHttpUrl() }.getOrNull() }
            .distinctBy { "${it.scheme}://${it.host}:${it.port}" }
            .ifEmpty { listOf("http://10.0.2.2:8080/api/v1/".toHttpUrl()) }
    }

    fun crear(sessionManager: SessionManager, json: Json): TalentoApi {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        val cliente = OkHttpClient.Builder()
            .addInterceptor(ServidorInterceptor(candidatos))
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(candidatos.first())
            .client(cliente)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TalentoApi::class.java)
    }
}

/**
 * Elige una sola vez el servidor que responde y reescribe las peticiones hacia él.
 * Así el mismo APK funciona en emulador, celular por Wi-Fi y adb reverse.
 */
private class ServidorInterceptor(private val candidatos: List<HttpUrl>) : okhttp3.Interceptor {
    @Volatile
    private var baseElegida: HttpUrl? = null

    private val sonda = OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(2, TimeUnit.SECONDS)
        .build()

    override fun intercept(chain: okhttp3.Interceptor.Chain): okhttp3.Response {
        val base = baseElegida ?: resolver()
        return try {
            chain.proceed(conBase(chain.request(), base))
        } catch (e: IOException) {
            baseElegida = null
            val nueva = resolver()
            if (nueva == base) throw e
            chain.proceed(conBase(chain.request(), nueva))
        }
    }

    private fun conBase(request: Request, base: HttpUrl): Request {
        val url = request.url.newBuilder()
            .scheme(base.scheme)
            .host(base.host)
            .port(base.port)
            .build()
        return request.newBuilder().url(url).build()
    }

    private fun resolver(): HttpUrl = synchronized(this) {
        baseElegida?.let { return it }
        for (base in candidatos) {
            val salud = base.newBuilder().encodedPath("/actuator/health").build()
            try {
                sonda.newCall(Request.Builder().url(salud).build()).execute().use {
                    baseElegida = base
                    return base
                }
            } catch (_: IOException) {
            }
        }
        val primera = candidatos.first()
        baseElegida = primera
        primera
    }
}

suspend fun <T> apiCall(json: Json, bloque: suspend () -> T): T {
    try {
        return bloque()
    } catch (e: HttpException) {
        val cuerpo = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        val error = cuerpo?.let {
            runCatching { json.decodeFromString<ErrorResponse>(it) }.getOrNull()
        }
        val mensaje = error?.mensaje
            ?: error?.erroresCampo?.values?.firstOrNull()
            ?: when (e.code()) {
                401 -> "Debe iniciar sesión para continuar"
                403 -> "No tiene permiso para realizar esta acción"
                404 -> "El recurso solicitado no existe"
                409 -> "La operación entra en conflicto con datos existentes"
                else -> "Error del servidor (${e.code()})"
            }
        throw ApiException(mensaje, e.code(), error?.erroresCampo)
    } catch (e: SocketTimeoutException) {
        throw ApiException("El servidor tardó demasiado en responder", 0)
    } catch (e: IOException) {
        throw ApiException("No se pudo conectar con el servidor. Verifique que el backend esté activo.", 0)
    }
}
