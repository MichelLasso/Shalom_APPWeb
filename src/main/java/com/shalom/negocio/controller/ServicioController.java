package com.shalom.negocio.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shalom.negocio.dto.ServicioRequest;
import com.shalom.negocio.dto.ServicioResponse;
import com.shalom.negocio.service.ServicioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/servicio")
public class ServicioController {

    private final ServicioService servicioService;

    public ServicioController(ServicioService servicioService) {
        this.servicioService = servicioService;
    }

    // Crear servicio
    @PostMapping
    public ResponseEntity<ServicioResponse> guardar(@Valid @RequestBody ServicioRequest request) {

        return ResponseEntity.ok(servicioService.guardar(request));

    }

    // Listar servicios disponibles
    @GetMapping
    public ResponseEntity<List<ServicioResponse>> listar() {

        return ResponseEntity.ok(servicioService.listar());

    }

    // Listar todos los servicios
    @GetMapping("/todos")
    public ResponseEntity<List<ServicioResponse>> listarTodos() {

        return ResponseEntity.ok(servicioService.listarTodos());
    }

    // Buscar servicio por ID
    @GetMapping("/{id}")
    public ResponseEntity<ServicioResponse> buscarId(@PathVariable Integer id) {

        return ResponseEntity.ok(servicioService.buscarId(id));

    }

    // Actualizar servicio
    @PutMapping("/{id}")
    public ResponseEntity<ServicioResponse> actualizar(@PathVariable Integer id, @Valid @RequestBody ServicioRequest request) {

        return ResponseEntity.ok(servicioService.actualizar(id, request));
    }

    // Cambiar estado de disponibilidad de un servicio
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {

        servicioService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}