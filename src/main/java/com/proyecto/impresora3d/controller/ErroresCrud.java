package com.proyecto.impresora3d.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;

@RestControllerAdvice(assignableTypes = {ControllerUsuario.class, ControllerRoles.class})
public class ErroresCrud {
    private static final Logger LOG = LoggerFactory.getLogger(ErroresCrud.class);
    private static final int MYSQL_REFERENCIA_INEXISTENTE = 1452;
    private static final int MYSQL_REFERENCIA_INEXISTENTE_SIN_DETALLE = 1216;

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorRespuesta> errorDeSolicitud(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode()).body(new ErrorRespuesta(error.getReason()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorRespuesta> formatoInvalido() {
        return ResponseEntity.badRequest().body(new ErrorRespuesta("El formato de la solicitud es inválido."));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    ResponseEntity<ErrorRespuesta> duplicado() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorRespuesta("El correo, documento o nombre de rol ya está registrado."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorRespuesta> integridad(DataIntegrityViolationException error) {
        if (error.getMostSpecificCause() instanceof SQLException sql) {
            if (sql.getErrorCode() == MYSQL_REFERENCIA_INEXISTENTE
                    || sql.getErrorCode() == MYSQL_REFERENCIA_INEXISTENTE_SIN_DETALLE) {
                return ResponseEntity.badRequest().body(new ErrorRespuesta("El rol o laboratorio no existe."));
            }
            LOG.warn("Error de integridad JDBC (SQLState={}, codigo={})", sql.getSQLState(), sql.getErrorCode());
        } else {
            LOG.warn("Error de integridad JDBC ({})", error.getMostSpecificCause().getClass().getSimpleName());
        }
        return ResponseEntity.internalServerError()
                .body(new ErrorRespuesta("No se pudo guardar el registro."));
    }

    record ErrorRespuesta(String mensaje) {
    }
}
