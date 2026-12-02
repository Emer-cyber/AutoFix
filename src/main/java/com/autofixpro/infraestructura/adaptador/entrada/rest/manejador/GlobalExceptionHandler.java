package com.autofixpro.infraestructura.adaptador.entrada.rest.manejador;

import com.autofixpro.dominio.excepcion.RecursoNoEncontradoExcepcion;
import com.autofixpro.dominio.excepcion.ReglaNegocioExcepcion;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ReglaNegocioExcepcion.class)
    public ResponseEntity<Map<String, Object>> manejarReglaNegocio(ReglaNegocioExcepcion ex, HttpServletRequest request) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, "Regla de Negocio Violada", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(RecursoNoEncontradoExcepcion.class)
    public ResponseEntity<Map<String, Object>> manejarNoEncontrado(RecursoNoEncontradoExcepcion ex, HttpServletRequest request) {
        return construirRespuesta(HttpStatus.NOT_FOUND, "Recurso No Encontrado", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errores = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errores.put(fe.getField(), fe.getDefaultMessage());
        }
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Error de Validación de Datos");
        body.put("detalles", errores);
        body.put("path", request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler({BadCredentialsException.class, com.autofixpro.dominio.excepcion.CredencialesInvalidasExcepcion.class})
    public ResponseEntity<Map<String, Object>> manejarBadCredentials(Exception ex, HttpServletRequest request) {
        return construirRespuesta(HttpStatus.UNAUTHORIZED, "No Autorizado", "Credenciales incorrectas o token inválido", request.getRequestURI());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> manejarAccesoDenegado(AccessDeniedException ex, HttpServletRequest request) {
        return construirRespuesta(HttpStatus.FORBIDDEN, "Acceso Denegado", "No tiene los permisos requeridos para esta acción", request.getRequestURI());
    }

    @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
            jakarta.validation.ConstraintViolationException.class})
    public ResponseEntity<Map<String, Object>> manejarFormato(Exception ex, HttpServletRequest request) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, "Datos inválidos", "Revise el formato y los valores enviados", request.getRequestURI());
    }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> manejarConflicto(Exception ex, HttpServletRequest request) {
        return construirRespuesta(HttpStatus.CONFLICT, "Conflicto", "El registro ya existe o tiene referencias que impiden esta operación", request.getRequestURI());
    }

    @ExceptionHandler({org.springframework.dao.CannotAcquireLockException.class,
            org.springframework.dao.OptimisticLockingFailureException.class})
    public ResponseEntity<Map<String, Object>> manejarConcurrencia(Exception ex, HttpServletRequest request) {
        return construirRespuesta(HttpStatus.CONFLICT, "Actualización simultánea", "Otro usuario está actualizando este registro. Inténtelo nuevamente", request.getRequestURI());
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> manejarRuta(Exception ex, HttpServletRequest request) {
        return construirRespuesta(HttpStatus.NOT_FOUND, "No encontrado", "La ruta solicitada no existe", request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarErrorGenerico(Exception ex, HttpServletRequest request) {
        org.slf4j.LoggerFactory.getLogger(getClass()).error("Error procesando {}", request.getRequestURI(), ex);
        return construirRespuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Error Interno", "No se pudo completar la operación", request.getRequestURI());
    }

    private ResponseEntity<Map<String, Object>> construirRespuesta(HttpStatus status, String error, String mensaje, String path) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", error);
        body.put("mensaje", mensaje);
        body.put("path", path);
        return ResponseEntity.status(status).body(body);
    }
}
