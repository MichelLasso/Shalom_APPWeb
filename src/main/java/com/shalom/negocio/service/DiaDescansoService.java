package com.shalom.negocio.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.shalom.negocio.dto.DiaDescansoRequest;
import com.shalom.negocio.dto.DiaDescansoResponse;
import com.shalom.negocio.entity.DiaDescanso;
import com.shalom.negocio.exception.DiaDescansoNoDisponibleException;
import com.shalom.negocio.exception.FechaDescansoInvalidaException;
import com.shalom.negocio.exception.RecursoNoEncontradoException;
import com.shalom.negocio.repository.DiaDescansoRepository;

@Service
public class DiaDescansoService {

    private final DiaDescansoRepository diaDescansoRepository;

    public DiaDescansoService(DiaDescansoRepository diaDescansoRepository) {
        this.diaDescansoRepository = diaDescansoRepository;
    }

    // Crear un período de descanso
    public DiaDescansoResponse guardar(DiaDescansoRequest request) {

        // Validar que la fecha de inicio sea anterior o igual a la fecha final
        if (request.getFechaInicio().isAfter(request.getFechaFin())) {
            throw new FechaDescansoInvalidaException("La fecha de inicio debe ser anterior o igual a la fecha de finalización");
        }

        // Verificar si existe otro período que se cruce
        if (diaDescansoRepository.existsByFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
            request.getFechaFin(),
            request.getFechaInicio())) {

            throw new DiaDescansoNoDisponibleException("El período de descanso se cruza con otro período existente");
        }

        DiaDescanso diaDescanso = new DiaDescanso();

        diaDescanso.setFechaInicio(request.getFechaInicio());
        diaDescanso.setFechaFin(request.getFechaFin());
        diaDescanso.setMotivo(request.getMotivo());

        DiaDescanso guardado = diaDescansoRepository.save(diaDescanso);

        return convertirRespuesta(guardado);
    }

    // Obtener todos los períodos de descanso
    public List<DiaDescansoResponse> listar() {

        return diaDescansoRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // Obtener un período de descanso por ID
    public DiaDescansoResponse obtenerPorId(Integer id) {

        DiaDescanso diaDescanso = diaDescansoRepository.findById(id).orElseThrow(() ->
            new RecursoNoEncontradoException("El período de descanso con ID " + id + " no existe"));

        return convertirRespuesta(diaDescanso);
    }

    // Actualizar un período de descanso
    public DiaDescansoResponse actualizar(Integer id,DiaDescansoRequest request) {

        DiaDescanso diaDescanso = diaDescansoRepository.findById(id).orElseThrow(() ->
            new RecursoNoEncontradoException("El período de descanso con ID " + id + " no existe"));

        // Validar fechas
        if (request.getFechaInicio().isAfter(request.getFechaFin())) {
            throw new FechaDescansoInvalidaException("La fecha de inicio debe ser anterior o igual a la fecha de finalización");
        }

        // Verificar solapamiento excluyendo el registro actual
        boolean solapado =diaDescansoRepository.existsByFechaInicioLessThanEqualAndFechaFinGreaterThanEqualAndIdNot(
            request.getFechaFin(),
            request.getFechaInicio(),
            id);

        if (solapado) {
            throw new DiaDescansoNoDisponibleException("El período de descanso se cruza con otro período existente");
        }

        diaDescanso.setFechaInicio(request.getFechaInicio());
        diaDescanso.setFechaFin(request.getFechaFin());
        diaDescanso.setMotivo(request.getMotivo());

        DiaDescanso actualizado =diaDescansoRepository.save(diaDescanso);

        return convertirRespuesta(actualizado);
    }

    // Eliminar un período de descanso
    public void eliminar(Integer id) {

        DiaDescanso diaDescanso = diaDescansoRepository.findById(id).orElseThrow(() ->
            new RecursoNoEncontradoException("El período de descanso con ID " + id + " no existe"));

        diaDescansoRepository.delete(diaDescanso);
    }

    // Convertir Entity a Response DTO
    private DiaDescansoResponse convertirRespuesta(DiaDescanso diaDescanso) {

        DiaDescansoResponse response = new DiaDescansoResponse();

        response.setId(diaDescanso.getId());
        response.setFechaInicio(diaDescanso.getFechaInicio());
        response.setFechaFin(diaDescanso.getFechaFin());
        response.setMotivo(diaDescanso.getMotivo());

        return response;
    }
}