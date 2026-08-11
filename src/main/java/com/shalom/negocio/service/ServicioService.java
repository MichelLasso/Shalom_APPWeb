package com.shalom.negocio.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.shalom.negocio.dto.ServicioRequest;
import com.shalom.negocio.dto.ServicioResponse;
import com.shalom.negocio.entity.Servicio;
import com.shalom.negocio.exception.RecursoNoEncontradoException;
import com.shalom.negocio.repository.ServicioRepository;

@Service
public class ServicioService {

    private final ServicioRepository servicioRepository;

    public ServicioService(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    // Crear servicio
    public ServicioResponse guardar(ServicioRequest request) {

        Servicio servicio = new Servicio();

        servicio.setNombre(request.getNombre());
        servicio.setDescripcion(request.getDescripcion());
        servicio.setPrecio(request.getPrecio());
        servicio.setDuracion(request.getDuracion());
        servicio.setEstado(true);

        Servicio guardado = servicioRepository.save(servicio);

        return convertirRespuesta(guardado);
    }

    // Listar servicios disponibles
    public List<ServicioResponse> listar() {

        return servicioRepository.findByEstadoTrue()
                .stream()
                .map(this::convertirRespuesta)
                .collect(Collectors.toList());
    }

    // listar todos los servicios
    public List<ServicioResponse> listarTodos() {

        return servicioRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .collect(Collectors.toList());
    }
    
    // Convertir entidad a Response
    private ServicioResponse convertirRespuesta(Servicio servicio) {

        ServicioResponse response = new ServicioResponse();

        response.setId(servicio.getId());
        response.setNombre(servicio.getNombre());
        response.setDescripcion(servicio.getDescripcion());
        response.setPrecio(servicio.getPrecio());
        response.setDuracion(servicio.getDuracion());
        response.setEstado(servicio.getEstado());

        return response;
    }

    // Buscar servicio por ID
    public ServicioResponse buscarId(Integer id) {

        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException("El servicio no existe"));

        return convertirRespuesta(servicio);
    }

    // Actualizar servicio
    public ServicioResponse actualizar(Integer id, ServicioRequest request) {

        Servicio servicio = servicioRepository.findById(id).orElseThrow(() ->
            new RecursoNoEncontradoException("El servicio no existe"));

        servicio.setNombre(request.getNombre());
        servicio.setDescripcion(request.getDescripcion());
        servicio.setPrecio(request.getPrecio());
        servicio.setDuracion(request.getDuracion());

        Servicio actualizado = servicioRepository.save(servicio);

        return convertirRespuesta(actualizado);
    }

    // Desactivar servicio
    public void eliminar(Integer id) {

        Servicio servicio = servicioRepository.findById(id).orElseThrow(() ->
            new RecursoNoEncontradoException("El servicio no existe"));

        servicio.setEstado(false);

        servicioRepository.save(servicio);
    }
}