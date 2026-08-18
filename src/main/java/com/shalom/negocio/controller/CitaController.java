package com.shalom.negocio.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shalom.negocio.dto.CitaRequest;
import com.shalom.negocio.dto.CitaResponse;
import com.shalom.negocio.service.CitaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/cita")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    // Crear una nueva cita
    @PostMapping("/{usuarioId}")
    public ResponseEntity<CitaResponse> guardar(@PathVariable Integer usuarioId, @Valid @RequestBody CitaRequest request) {

        return ResponseEntity.ok(citaService.guardar(request, usuarioId));
    }

    // Obtener todas las citas
    @GetMapping
    public ResponseEntity<List<CitaResponse>> listar() {

        return ResponseEntity.ok(citaService.listar());
    }

    // Obtener una cita específica por ID
    @GetMapping("/{id}")
    public ResponseEntity<CitaResponse> obtenerPorId(@PathVariable Integer id) {

        return ResponseEntity.ok(citaService.obtenerPorId(id));
    }

    // Aceptar una cita
    @PatchMapping("/{id}/aceptar")
    public ResponseEntity<CitaResponse> aceptar(@PathVariable Integer id) {

        return ResponseEntity.ok(citaService.aceptar(id));
    }

    // Rechazar una cita
    @PatchMapping("/{id}/rechazar")
    public ResponseEntity<CitaResponse> rechazar(@PathVariable Integer id) {

        return ResponseEntity.ok(citaService.rechazar(id));
    }

    // Cancelar una cita
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<CitaResponse> cancelar(@PathVariable Integer id) {

        return ResponseEntity.ok(citaService.cancelar(id));
    }
    // Marcar una cita como no asistida
    @PatchMapping("/{id}/no-asistio")
    public ResponseEntity<CitaResponse> marcarNoAsistio(@PathVariable Integer id) {

        return ResponseEntity.ok(citaService.marcarNoAsistio(id));
    }

    // Reprogramar una cita
    @PatchMapping("/{id}/reprogramar")
    public ResponseEntity<CitaResponse> reprogramar(
            @PathVariable Integer id,
            @RequestParam LocalDate nuevaFecha,
            @RequestParam LocalTime nuevaHoraInicio) {

        return ResponseEntity.ok(
                citaService.reprogramar(
                        id,
                        nuevaFecha,
                        nuevaHoraInicio
                )
        );
    }
}