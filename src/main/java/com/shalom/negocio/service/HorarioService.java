package com.shalom.negocio.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.shalom.negocio.dto.HorarioRequest;
import com.shalom.negocio.dto.HorarioResponse;
import com.shalom.negocio.entity.Horario;
import com.shalom.negocio.exception.HoraHorarioInvalidaException;
import com.shalom.negocio.exception.HorarioNoDisponibleException;
import com.shalom.negocio.exception.RecursoNoEncontradoException;
import com.shalom.negocio.repository.HorarioRepository;

@Service
public class HorarioService {

    private final HorarioRepository horarioRepository;

    public HorarioService(HorarioRepository horarioRepository) {
        this.horarioRepository = horarioRepository;
    }

    public HorarioResponse guardar(HorarioRequest request) {

        // Validar hora de inicio y hora final
        if (!request.getHoraInicio().isBefore(request.getHoraFin())) {
            throw new HoraHorarioInvalidaException(
                    "La hora de inicio debe ser anterior a la hora de finalización"
            );
        }

        // Verificar si existe un horario que se cruza
        if (horarioRepository
                .existsByDiaSemanaAndActivoTrueAndHoraInicioLessThanAndHoraFinGreaterThan(
                        request.getDiaSemana(),
                        request.getHoraFin(),
                        request.getHoraInicio())) {

            throw new HorarioNoDisponibleException(
                    "El horario ingresado se cruza con otro horario activo del mismo día"
            );
        }

        Horario horario = new Horario();

        horario.setDiaSemana(request.getDiaSemana());
        horario.setHoraInicio(request.getHoraInicio());
        horario.setHoraFin(request.getHoraFin());
        horario.setActivo(true);

        Horario guardado = horarioRepository.save(horario);

        return convertirRespuesta(guardado);
    }

    // Convertir Entity a Response DTO
    private HorarioResponse convertirRespuesta(Horario horario) {

        HorarioResponse response = new HorarioResponse();

        response.setId(horario.getId());
        response.setDiaSemana(horario.getDiaSemana());
        response.setHoraInicio(horario.getHoraInicio());
        response.setHoraFin(horario.getHoraFin());
        response.setActivo(horario.getActivo());

        return response;
    }

    // Obtener todos los horarios
    public List<HorarioResponse> listar() {

        // Obtener todos los horarios registrados en la base de datos
        List<Horario> horarios = horarioRepository.findAll();

        // Convertir cada entidad en un Response DTO
        return horarios.stream()
                .map(this::convertirRespuesta)
                .toList();
    }
    
    // Obtener un horario por su ID
    public HorarioResponse obtenerPorId(Integer id) {

        // Buscar el horario por ID; si no existe, lanzar error 404
        Horario horario = horarioRepository.findById(id).orElseThrow(() ->
            new RecursoNoEncontradoException("El horario con ID " + id + " no existe"));

        // Convertir la entidad encontrada en Response DTO
        return convertirRespuesta(horario);
    }

    // Actualizar un horario existente
    public HorarioResponse actualizar(Integer id, HorarioRequest request) {

        // Buscar el horario que se desea actualizar
        Horario horario = horarioRepository.findById(id).orElseThrow(() ->
                    new RecursoNoEncontradoException("El horario con ID " + id + " no existe"));

        // Validar que la hora de inicio sea anterior a la hora de finalización
        if (!request.getHoraInicio().isBefore(request.getHoraFin())) {
            throw new HoraHorarioInvalidaException("La hora de inicio debe ser anterior a la hora de finalización");
        }

        // Verificar si existe OTRO horario que se cruce con el horario actualizado
        boolean solapado = horarioRepository.existsByDiaSemanaAndActivoTrueAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                request.getDiaSemana(),
                request.getHoraFin(),
                request.getHoraInicio(),
                id
        );

        if (solapado) {

            throw new HorarioNoDisponibleException("El horario ingresado se cruza con otro horario activo del mismo día");
        }

        // Actualizar los datos del horario
        horario.setDiaSemana(request.getDiaSemana());
        horario.setHoraInicio(request.getHoraInicio());
        horario.setHoraFin(request.getHoraFin());

        // Guardar los cambios
        Horario actualizado = horarioRepository.save(horario);

        // Convertir la entidad actualizada en Response DTO
        return convertirRespuesta(actualizado);

    }

    // Cambiar el estado de un horario entre activo e inactivo
    public HorarioResponse cambiarEstado(Integer id) {

        // Buscar el horario
        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() ->new RecursoNoEncontradoException("El horario con ID " + id + " no existe"));

        // Invertir el estado actual
        horario.setActivo(!horario.getActivo());

        // Guardar el nuevo estado
        Horario actualizado = horarioRepository.save(horario);

        // Devolver el horario actualizado
        return convertirRespuesta(actualizado);
    }
}