package com.talentolocal.app

import android.app.Application
import android.content.Context
import com.talentolocal.app.core.network.ApiClient
import com.talentolocal.app.core.network.TalentoApi
import com.talentolocal.app.core.session.SessionManager
import com.talentolocal.app.core.session.TokenStore
import com.talentolocal.app.data.AppEvents
import com.talentolocal.app.data.AuthRepository
import com.talentolocal.app.data.CatalogRepository
import com.talentolocal.app.data.CommentRepository
import com.talentolocal.app.data.PostRepository
import com.talentolocal.app.data.UserRepository
import kotlinx.serialization.json.Json

class AppContainer(context: Context) {
    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        isLenient = true
    }

    val sessionManager = SessionManager(TokenStore(context))
    val events = AppEvents()
    val api: TalentoApi = ApiClient.crear(sessionManager, json)

    val authRepository = AuthRepository(api, json, sessionManager)
    val userRepository = UserRepository(api, json)
    val postRepository = PostRepository(api, json, events)
    val commentRepository = CommentRepository(api, json)
    val catalogRepository = CatalogRepository(api, json)
}

class TalentoLocalApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
