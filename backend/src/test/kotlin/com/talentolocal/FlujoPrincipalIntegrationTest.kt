package com.talentolocal

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.hamcrest.Matchers.greaterThanOrEqualTo
import org.hamcrest.Matchers.hasSize
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FlujoPrincipalIntegrationTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val objectMapper: ObjectMapper
) {

    private val sufijo = UUID.randomUUID().toString().take(8)

    @Test
    fun `recorrido completo de autenticacion publicaciones e interacciones`() {
        val correoAna = "ana.$sufijo@test.co"
        val correoCarlos = "carlos.$sufijo@test.co"

        // 1. Registro y login
        val registroAna = registrar("Ana Integración", correoAna)
        val tokenAna = registroAna["token"].asText()
        registrar("Carlos Integración", correoCarlos)
        val tokenCarlos = login(correoCarlos, "Clave1234")

        // 2. Perfil propio y edición
        mockMvc.perform(get("/api/v1/users/me").header("Authorization", bearer(tokenAna)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.correo").value(correoAna))

        val perfilActualizado = """
            {"nombre":"Ana Actualizada","correo":"$correoAna","biografia":"Apuntes de ingeniería",
             "institucion":"Universidad Demo","carrera":"Sistemas","ciudad":"Bogotá","fotoUrl":null}
        """.trimIndent()
        mockMvc.perform(
            put("/api/v1/users/me")
                .header("Authorization", bearer(tokenAna))
                .contentType(MediaType.APPLICATION_JSON)
                .content(perfilActualizado)
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$.nombre").value("Ana Actualizada"))

        val idAna = objectMapper.readTree(
            mockMvc.perform(get("/api/v1/users/me").header("Authorization", bearer(tokenAna)))
                .andReturn().response.contentAsString
        )["id"].asLong()

        // El perfil público no expone el correo.
        mockMvc.perform(get("/api/v1/users/$idAna"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.nombre").value("Ana Actualizada"))
            .andExpect(jsonPath("$.correo").doesNotExist())

        // 3. Crear publicación
        val categoriaId = objectMapper.readTree(
            mockMvc.perform(get("/api/v1/categories")).andReturn().response.contentAsString
        ).first()["id"].asLong()

        val titulo = "Aprendizaje cooperativo $sufijo"
        val cuerpo = """
            {"titulo":"$titulo","descripcion":"Guía sobre aprendizaje cooperativo en el aula",
             "contenido":"El aprendizaje cooperativo organiza al grupo en roles complementarios y promueve la responsabilidad individual.",
             "tipoContenido":"TUTORIAL","categoriaId":$categoriaId,
             "imagenUrl":null,"enlaceExterno":"https://example.org/recurso","etiquetas":["educación","trabajo en equipo"]}
        """.trimIndent()
        val creada = mockMvc.perform(
            post("/api/v1/posts")
                .header("Authorization", bearer(tokenAna))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo)
        ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.titulo").value(titulo))
            .andExpect(jsonPath("$.cantidadMeGusta").value(0))
            .andReturn()
        val postId = objectMapper.readTree(creada.response.contentAsString)["id"].asLong()

        // 4. Feed, búsqueda y detalle público
        mockMvc.perform(get("/api/v1/posts").param("q", sufijo).param("tamano", "5"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.contenido", hasSize<Any>(1)))
            .andExpect(jsonPath("$.contenido[0].id").value(postId))

        mockMvc.perform(get("/api/v1/posts/$postId"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.autor.nombre").value("Ana Actualizada"))
            .andExpect(jsonPath("$.etiquetas", hasSize<Any>(2)))

        // 5. Interacciones de Carlos
        mockMvc.perform(post("/api/v1/posts/$postId/like").header("Authorization", bearer(tokenCarlos)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.activo").value(true))
            .andExpect(jsonPath("$.cantidad").value(1))

        // La segunda llamada es idempotente y no duplica.
        mockMvc.perform(post("/api/v1/posts/$postId/like").header("Authorization", bearer(tokenCarlos)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.cantidad").value(1))

        val comentario = mockMvc.perform(
            post("/api/v1/posts/$postId/comments")
                .header("Authorization", bearer(tokenCarlos))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"contenido":"Excelente recurso, gracias por compartirlo."}""")
        ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.esPropio").value(true))
            .andReturn()
        val comentarioId = objectMapper.readTree(comentario.response.contentAsString)["id"].asLong()

        mockMvc.perform(get("/api/v1/posts/$postId/comments").header("Authorization", bearer(tokenCarlos)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.contenido", hasSize<Any>(1)))

        mockMvc.perform(post("/api/v1/posts/$postId/save").header("Authorization", bearer(tokenCarlos)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.activo").value(true))

        mockMvc.perform(get("/api/v1/users/me/saved").header("Authorization", bearer(tokenCarlos)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.contenido[0].id").value(postId))

        // 6. Permisos: Carlos no puede editar ni eliminar una publicación de Ana.
        mockMvc.perform(
            put("/api/v1/posts/$postId")
                .header("Authorization", bearer(tokenCarlos))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo)
        ).andExpect(status().isForbidden)

        mockMvc.perform(delete("/api/v1/posts/$postId").header("Authorization", bearer(tokenCarlos)))
            .andExpect(status().isForbidden)

        // 7. El autor edita.
        val cuerpoEditado = cuerpo.replace(titulo, "$titulo (actualizado)")
        mockMvc.perform(
            put("/api/v1/posts/$postId")
                .header("Authorization", bearer(tokenAna))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoEditado)
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$.titulo").value("$titulo (actualizado)"))

        // 8. Quitar interacciones y comentario propio.
        mockMvc.perform(delete("/api/v1/posts/$postId/like").header("Authorization", bearer(tokenCarlos)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.cantidad").value(0))

        mockMvc.perform(delete("/api/v1/posts/$postId/save").header("Authorization", bearer(tokenCarlos)))
            .andExpect(status().isOk)

        mockMvc.perform(delete("/api/v1/comments/$comentarioId").header("Authorization", bearer(tokenCarlos)))
            .andExpect(status().isNoContent)

        // 9. El autor elimina (borrado lógico) y deja de ser visible.
        mockMvc.perform(delete("/api/v1/posts/$postId").header("Authorization", bearer(tokenAna)))
            .andExpect(status().isNoContent)

        mockMvc.perform(get("/api/v1/posts/$postId"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `errores de validacion autenticacion duplicados y recursos inexistentes`() {
        val correo = "validacion.$sufijo@test.co"
        registrar("Usuario Validación", correo)

        // Correo duplicado
        mockMvc.perform(
            post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"nombre":"Otro","correo":"$correo","password":"Clave1234"}""")
        ).andExpect(status().isConflict)

        // Datos inválidos
        mockMvc.perform(
            post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"nombre":"A","correo":"no-es-correo","password":"123"}""")
        ).andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.erroresCampo").exists())

        // Sin token
        mockMvc.perform(
            post("/api/v1/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        ).andExpect(status().isUnauthorized)

        // Credenciales incorrectas
        mockMvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"correo":"$correo","password":"Incorrecta123"}""")
        ).andExpect(status().isUnauthorized)

        // Recurso inexistente
        mockMvc.perform(get("/api/v1/posts/99999999"))
            .andExpect(status().isNotFound)

        // Token inválido
        mockMvc.perform(get("/api/v1/users/me").header("Authorization", "Bearer token.invalido"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `administrador puede consultar usuarios y un usuario normal no`() {
        val tokenAdmin = login("admin@talentolocal.co", "Admin123*")
        mockMvc.perform(get("/api/v1/admin/users").header("Authorization", bearer(tokenAdmin)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.totalElementos", greaterThanOrEqualTo(1)))

        val correo = "normal.$sufijo@test.co"
        val tokenNormal = registrar("Usuario Normal", correo)["token"].asText()
        mockMvc.perform(get("/api/v1/admin/users").header("Authorization", bearer(tokenNormal)))
            .andExpect(status().isForbidden)
    }

    private fun registrar(nombre: String, correo: String): JsonNode {
        val resultado = mockMvc.perform(
            post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"nombre":"$nombre","correo":"$correo","password":"Clave1234"}""")
        ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.token").isNotEmpty)
            .andReturn()
        return objectMapper.readTree(resultado.response.contentAsString)
    }

    private fun login(correo: String, password: String): String {
        val resultado = mockMvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"correo":"$correo","password":"$password"}""")
        ).andExpect(status().isOk)
            .andReturn()
        return objectMapper.readTree(resultado.response.contentAsString)["token"].asText()
    }

    private fun bearer(token: String) = "Bearer $token"
}
