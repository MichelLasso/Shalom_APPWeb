package com.shalom.negocio.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shalom.negocio.dto.ConfiguracionRequest;
import com.shalom.negocio.dto.ConfiguracionResponse;
import com.shalom.negocio.entity.Configuracion;
import com.shalom.negocio.service.ConfiguracionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/configuracion")
public class ConfiguracionController {

    private final ConfiguracionService configuracionService;

    public ConfiguracionController(ConfiguracionService configuracionService) {
        this.configuracionService = configuracionService;
    }

    // Crear o actualizar configuración
    @PutMapping
    public ResponseEntity<ConfiguracionResponse> guardar(@Valid @RequestBody ConfiguracionRequest request) {
        return ResponseEntity.ok(configuracionService.guardar(request));
    }

    // Obtener los datos de configuración
    @GetMapping
    public ResponseEntity<ConfiguracionResponse> obtener() {
        return ResponseEntity.ok(configuracionService.obtener());
    }
}