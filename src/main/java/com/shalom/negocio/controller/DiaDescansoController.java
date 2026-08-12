package com.shalom.negocio.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shalom.negocio.dto.DiaDescansoRequest;
import com.shalom.negocio.dto.DiaDescansoResponse;
import com.shalom.negocio.service.DiaDescansoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/dia-descanso")
public class DiaDescansoController {

    private final DiaDescansoService diaDescansoService;

    public DiaDescansoController(DiaDescansoService diaDescansoService) {
        this.diaDescansoService = diaDescansoService;
    }

    // Crear un período de descanso
    @PostMapping
    public ResponseEntity<DiaDescansoResponse> guardar( @Valid @RequestBody DiaDescansoRequest request) {

        return ResponseEntity.ok(diaDescansoService.guardar(request));
    }

    // Obtener todos los períodos de descanso
    @GetMapping
    public ResponseEntity<List<DiaDescansoResponse>> listar() {

        return ResponseEntity.ok(diaDescansoService.listar());
    }

    // Obtener un período de descanso por ID
    @GetMapping("/{id}")
    public ResponseEntity<DiaDescansoResponse> obtenerPorId(@PathVariable Integer id) {

        return ResponseEntity.ok(diaDescansoService.obtenerPorId(id));
    }

    // Actualizar un período de descanso
    @PutMapping("/{id}")
    public ResponseEntity<DiaDescansoResponse> actualizar(@PathVariable Integer id,@Valid @RequestBody DiaDescansoRequest request) {

        return ResponseEntity.ok(diaDescansoService.actualizar(id, request));
    }

    // Eliminar un período de descanso
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {

        diaDescansoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}