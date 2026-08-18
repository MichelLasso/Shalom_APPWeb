package com.shalom.negocio.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    // 404 - recurso no encontrado
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<String> manejarRecurso(
            RecursoNoEncontradoException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    // 400 - datos inválidos
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarValidaciones(
            MethodArgumentNotValidException ex) {

        Map<String, String> errores = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                    errores.put(
                        error.getField(),
                        error.getDefaultMessage()
                    )
                );

        return ResponseEntity
                .badRequest()
                .body(errores);
    }

    // 409 - correo ya registrado
    @ExceptionHandler(CorreoYaRegistradoException.class)
    public ResponseEntity<String> manejarCorreoDuplicado(
            CorreoYaRegistradoException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    // Manejar horarios que se cruzan con otro horario existente
    @ExceptionHandler(HorarioNoDisponibleException.class)
    public ResponseEntity<String> manejarHorarioSolapado(HorarioNoDisponibleException ex) {
        // Devolver código 409 indicando conflicto con un recurso existente
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    // Manejar horarios con horas inválidas
    @ExceptionHandler(HoraHorarioInvalidaException.class)
    public ResponseEntity<String> manejarHoraHorarioInvalida(HoraHorarioInvalidaException ex) {

        // Devolver código 400 porque los datos enviados son inválidos
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    // Manejar fechas de descanso inválidas
    @ExceptionHandler(FechaDescansoInvalidaException.class)
    public ResponseEntity<String> manejarFechaDescansoInvalida(FechaDescansoInvalidaException ex) {

        // Devolver código 400 porque las fechas enviadas son inválidas
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    // Manejar períodos de descanso que se cruzan
    @ExceptionHandler(DiaDescansoNoDisponibleException.class)
    public ResponseEntity<String> manejarDiaDescansoNoDisponible(DiaDescansoNoDisponibleException ex) {

        // Devolver código 409 porque existe un conflicto con otro período
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    // Manejar citas en días de descanso
    @ExceptionHandler(CitaEnDiaDescansoException.class)
    public ResponseEntity<String> manejarCitaEnDiaDescanso(
            CitaEnDiaDescansoException ex) {

        // Devolver código 409 porque el día no está disponible
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    // Manejar citas fuera del horario laboral
    @ExceptionHandler(CitaFueraHorarioException.class)
    public ResponseEntity<String> manejarCitaFueraHorario(
            CitaFueraHorarioException ex) {

        // Devolver código 400 porque el horario solicitado no es válido
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    // Manejar horarios de citas ocupados
    @ExceptionHandler(HorarioCitaNoDisponibleException.class)
    public ResponseEntity<String> manejarHorarioCitaNoDisponible(
            HorarioCitaNoDisponibleException ex) {

        // Devolver código 409 porque existe otra cita en ese horario
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    // Manejar servicios que no están disponibles
    @ExceptionHandler(ServicioNoDisponibleException.class)
    public ResponseEntity<String> manejarServicioNoDisponible(
            ServicioNoDisponibleException ex) {

        // Devolver código 409 porque el servicio no puede ser reservado
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    // Manejar operaciones no permitidas según el estado de la cita
    @ExceptionHandler(EstadoCitaInvalidoException.class)
    public ResponseEntity<String> manejarEstadoCitaInvalido(
            EstadoCitaInvalidoException ex) {

        // Devolver código 409 porque el estado actual
        // de la cita entra en conflicto con la operación solicitada
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    // Manejar fechas de citas inválidas
    @ExceptionHandler(FechaCitaInvalidaException.class)
    public ResponseEntity<String> manejarFechaCitaInvalida(
            FechaCitaInvalidaException ex) {

        // Devolver código 400 porque la fecha enviada no es válida
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }
}