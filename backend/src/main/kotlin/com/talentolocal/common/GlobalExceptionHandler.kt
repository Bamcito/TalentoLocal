package com.talentolocal.common

import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.resource.NoResourceFoundException
import java.time.Instant

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(NotFoundException::class)
    fun noEncontrado(ex: NotFoundException, request: HttpServletRequest) =
        error(HttpStatus.NOT_FOUND, ex.message ?: "Recurso no encontrado", request)

    @ExceptionHandler(ConflictException::class)
    fun conflicto(ex: ConflictException, request: HttpServletRequest) =
        error(HttpStatus.CONFLICT, ex.message ?: "Conflicto con datos existentes", request)

    @ExceptionHandler(ForbiddenException::class)
    fun prohibido(ex: ForbiddenException, request: HttpServletRequest) =
        error(HttpStatus.FORBIDDEN, ex.message ?: "No tiene permiso para realizar esta acción", request)

    @ExceptionHandler(BadRequestException::class)
    fun solicitudInvalida(ex: BadRequestException, request: HttpServletRequest) =
        error(HttpStatus.BAD_REQUEST, ex.message ?: "Solicitud inválida", request)

    @ExceptionHandler(BadCredentialsException::class)
    fun credencialesInvalidas(ex: BadCredentialsException, request: HttpServletRequest) =
        error(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos", request)

    @ExceptionHandler(AccessDeniedException::class)
    fun accesoDenegado(ex: AccessDeniedException, request: HttpServletRequest) =
        error(HttpStatus.FORBIDDEN, "No tiene permiso para realizar esta acción", request)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validacion(ex: MethodArgumentNotValidException, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        val errores = ex.bindingResult.allErrors.associate { error ->
            val campo = (error as? FieldError)?.field ?: "general"
            campo to (error.defaultMessage ?: "Valor inválido")
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(
                fecha = Instant.now(),
                estado = 400,
                error = "Solicitud inválida",
                mensaje = "Revise los campos señalados",
                ruta = request.requestURI,
                erroresCampo = errores
            )
        )
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun validacionParametros(ex: ConstraintViolationException, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        val errores = ex.constraintViolations.associate { it.propertyPath.toString() to it.message }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
            ErrorResponse(
                fecha = Instant.now(),
                estado = 400,
                error = "Solicitud inválida",
                mensaje = "Revise los parámetros enviados",
                ruta = request.requestURI,
                erroresCampo = errores
            )
        )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun cuerpoIlegible(ex: HttpMessageNotReadableException, request: HttpServletRequest) =
        error(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es válido", request)

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun tipoInvalido(ex: MethodArgumentTypeMismatchException, request: HttpServletRequest) =
        error(HttpStatus.BAD_REQUEST, "El valor de '${ex.name}' no es válido", request)

    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun parametroFaltante(ex: MissingServletRequestParameterException, request: HttpServletRequest) =
        error(HttpStatus.BAD_REQUEST, "Falta el parámetro '${ex.parameterName}'", request)

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun integridad(ex: DataIntegrityViolationException, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        log.warn("Violación de integridad: {}", ex.mostSpecificCause.message)
        return error(HttpStatus.CONFLICT, "La operación entra en conflicto con datos existentes", request)
    }

    @ExceptionHandler(NoResourceFoundException::class)
    fun recursoNoEncontrado(ex: NoResourceFoundException, request: HttpServletRequest) =
        error(HttpStatus.NOT_FOUND, "Recurso no encontrado", request)

    @ExceptionHandler(Exception::class)
    fun errorInterno(ex: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        log.error("Error no controlado en {}", request.requestURI, ex)
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error interno", request)
    }

    private fun error(status: HttpStatus, mensaje: String, request: HttpServletRequest): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(status).body(
            ErrorResponse(
                fecha = Instant.now(),
                estado = status.value(),
                error = status.reasonPhrase,
                mensaje = mensaje,
                ruta = request.requestURI
            )
        )
}
