package com.shalom.negocio.controller;

import com.shalom.negocio.dto.HorarioRequest;
import com.shalom.negocio.dto.HorarioResponse;
import com.shalom.negocio.service.HorarioService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/horario")
public class HorarioController {

    private final HorarioService horarioService;

    public HorarioController(HorarioService horarioService) {
        this.horarioService = horarioService;
    }

    // Crear un nuevo horario
    @PostMapping
    public ResponseEntity<HorarioResponse> guardar(@Valid @RequestBody HorarioRequest request) {

        // Enviar los datos recibidos al Service para validar y guardar
        return ResponseEntity.ok(horarioService.guardar(request));
    }

    // Obtener todos los horarios
    @GetMapping
    public ResponseEntity<List<HorarioResponse>> listar() {

        // Solicitar al Service la lista de horarios
        return ResponseEntity.ok(
                horarioService.listar()
        );
    }

    // Obtener un horario específico por su ID
    @GetMapping("/{id}")
    public ResponseEntity<HorarioResponse> obtenerPorId(@PathVariable Integer id) {

        // Solicitar al Service el horario correspondiente
        return ResponseEntity.ok(horarioService.obtenerPorId(id));
    }

    // Activar o desactivar un horario
    @PatchMapping("/{id}/estado")
    public ResponseEntity<HorarioResponse> cambiarEstado(@PathVariable Integer id) {

        // Solicitar al Service el cambio de estado
        return ResponseEntity.ok(horarioService.cambiarEstado(id));
    }

    // Actualizar un horario existente
    @PutMapping("/{id}")
    public ResponseEntity<HorarioResponse> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody HorarioRequest request) {

        // Enviar los datos al Service para validar y actualizar
        return ResponseEntity.ok(
                horarioService.actualizar(id, request)
        );
    }
}