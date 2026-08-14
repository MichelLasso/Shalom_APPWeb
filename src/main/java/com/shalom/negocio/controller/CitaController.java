package com.shalom.negocio.controller;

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
}