package com.talentolocal.app.core.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TalentoApi {

    @POST("auth/register")
    suspend fun registrar(@Body request: RegistroRequest): AuthResponse

    @POST("auth/login")
    suspend fun iniciarSesion(@Body request: LoginRequest): AuthResponse

    @GET("users/me")
    suspend fun miPerfil(): Usuario

    @PUT("users/me")
    suspend fun actualizarMiPerfil(@Body request: ActualizarPerfilRequest): Usuario

    @GET("users/{id}")
    suspend fun perfilPublico(@Path("id") id: Long): PerfilPublico

    @GET("users/me/posts")
    suspend fun misPublicaciones(
        @Query("pagina") pagina: Int = 0,
        @Query("tamano") tamano: Int = 20
    ): PageResponse<PublicacionResumen>

    @GET("users/me/saved")
    suspend fun publicacionesGuardadas(
        @Query("pagina") pagina: Int = 0,
        @Query("tamano") tamano: Int = 20
    ): PageResponse<PublicacionResumen>

    @GET("posts")
    suspend fun feed(
        @Query("q") q: String? = null,
        @Query("categoriaId") categoriaId: Long? = null,
        @Query("tipo") tipo: String? = null,
        @Query("pagina") pagina: Int = 0,
        @Query("tamano") tamano: Int = 10
    ): PageResponse<PublicacionResumen>

    @GET("posts/{id}")
    suspend fun detallePublicacion(@Path("id") id: Long): PublicacionDetalle

    @GET("posts/user/{userId}")
    suspend fun publicacionesDeUsuario(
        @Path("userId") userId: Long,
        @Query("pagina") pagina: Int = 0,
        @Query("tamano") tamano: Int = 20
    ): PageResponse<PublicacionResumen>

    @POST("posts")
    suspend fun crearPublicacion(@Body request: CrearPublicacionRequest): PublicacionDetalle

    @PUT("posts/{id}")
    suspend fun actualizarPublicacion(
        @Path("id") id: Long,
        @Body request: CrearPublicacionRequest
    ): PublicacionDetalle

    @DELETE("posts/{id}")
    suspend fun eliminarPublicacion(@Path("id") id: Long)

    @POST("posts/{id}/like")
    suspend fun darMeGusta(@Path("id") id: Long): InteraccionResponse

    @DELETE("posts/{id}/like")
    suspend fun quitarMeGusta(@Path("id") id: Long): InteraccionResponse

    @POST("posts/{id}/save")
    suspend fun guardarPublicacion(@Path("id") id: Long): InteraccionResponse

    @DELETE("posts/{id}/save")
    suspend fun quitarGuardada(@Path("id") id: Long): InteraccionResponse

    @GET("posts/{postId}/comments")
    suspend fun comentarios(
        @Path("postId") postId: Long,
        @Query("pagina") pagina: Int = 0,
        @Query("tamano") tamano: Int = 100
    ): PageResponse<Comentario>

    @POST("posts/{postId}/comments")
    suspend fun crearComentario(
        @Path("postId") postId: Long,
        @Body request: CrearComentarioRequest
    ): Comentario

    @DELETE("comments/{commentId}")
    suspend fun eliminarComentario(@Path("commentId") commentId: Long)

    @GET("categories")
    suspend fun categorias(): List<Categoria>

    @GET("tags")
    suspend fun etiquetas(): List<Etiqueta>
}
