package com.laesquina.api;

import com.laesquina.api.dto.MensajeDto;
import com.laesquina.dominio.excepciones.ReglaNegocioException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Convierte las excepciones en respuestas JSON con un mensaje claro.
 */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<MensajeDto> reglaDeNegocio(ReglaNegocioException e) {
        return ResponseEntity.badRequest().body(new MensajeDto(e.getMessage()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<MensajeDto> datosInvalidos(Exception e) {
        return ResponseEntity.badRequest().body(new MensajeDto("Los datos enviados no son válidos."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<MensajeDto> integridad(DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new MensajeDto("La operación incumple una restricción de la base de datos."));
    }
}
