package com.shalom.negocio.service;

import org.springframework.stereotype.Service;

import com.shalom.negocio.dto.ConfiguracionRequest;
import com.shalom.negocio.dto.ConfiguracionResponse;
import com.shalom.negocio.entity.Configuracion;
import com.shalom.negocio.exception.RecursoNoEncontradoException;
import com.shalom.negocio.repository.ConfiguracionRepository;

@Service
public class ConfiguracionService {

    private final ConfiguracionRepository configuracionRepository;

    public ConfiguracionService(ConfiguracionRepository configuracionRepository) {
        this.configuracionRepository = configuracionRepository;
    }

    // Crear o actualizar configuración
    public ConfiguracionResponse guardar(ConfiguracionRequest request) {

        Configuracion configuracion;

        if (configuracionRepository.count() == 0) {
            configuracion = new Configuracion();
        } else {
            configuracion = configuracionRepository.findAll().get(0);
        }

        configuracion.setDuracionEntreCitas(request.getDuracionEntreCitas());
        configuracion.setPoliticaCancelacion(request.getPoliticaCancelacion());

        Configuracion guardada = configuracionRepository.save(configuracion);

        return convertirRespuesta(guardada);
    }

    // Convertir el dto a configuracion
    private ConfiguracionResponse convertirRespuesta(Configuracion configuracion) {

        ConfiguracionResponse response = new ConfiguracionResponse();

        response.setId(configuracion.getId());
        response.setDuracionEntreCitas(configuracion.getDuracionEntreCitas());
        response.setPoliticaCancelacion(configuracion.getPoliticaCancelacion());

        return response;
    }

    // Obtener configuración
    public ConfiguracionResponse obtener() {

        Configuracion configuracion = configuracionRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("La configuración del salón no existe"));

        return convertirRespuesta(configuracion);
    }
}