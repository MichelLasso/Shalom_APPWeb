package com.shalom.negocio.service;

import org.springframework.stereotype.Service;

import com.shalom.negocio.dto.CitaRequest;
import com.shalom.negocio.entity.Cita;
import com.shalom.negocio.entity.CitaServicio;
import com.shalom.negocio.entity.Servicio;
import com.shalom.negocio.entity.Usuario;
import com.shalom.negocio.enums.EstadoCita;
import com.shalom.negocio.enums.EstadoPago;
import com.shalom.negocio.exception.RecursoNoEncontradoException;
import com.shalom.negocio.repository.CitaRepository;
import com.shalom.negocio.repository.CitaServicioRepository;
import com.shalom.negocio.repository.ServicioRepository;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final CitaServicioRepository citaServicioRepository;
    private final ServicioRepository servicioRepository;

    public CitaService(CitaRepository citaRepository, CitaServicioRepository citaServicioRepository, ServicioRepository servicioRepository) {

        this.citaRepository = citaRepository;
        this.citaServicioRepository = citaServicioRepository;
        this.servicioRepository = servicioRepository;

    }
    /* 
    // Crear una cita
    public Cita guardar(CitaRequest request, Usuario usuario) {

        // Validar hora de inicio y hora final
        if (!request.getHoraInicio().isBefore(request.getHoraFin())) {
            throw new RuntimeException("La hora de inicio debe ser anterior a la hora de finalización");
        }

        Cita cita = new Cita();

        cita.setFechaCita(request.getFechaCita());
        cita.setHoraInicio(request.getHoraInicio());
        cita.setHoraFin(request.getHoraFin());

        cita.setEstado(EstadoCita.PENDIENTE);
        cita.setEstadoPago(EstadoPago.PENDIENTE);

        cita.setObservaciones(request.getObservaciones());
        cita.setUsuario(usuario);

        // verificamos si los servicios seleccionados existen
        for (Integer servicioId : request.getServiciosIds()) {

            Servicio servicio = servicioRepository.findById(servicioId).orElseThrow(() ->
                new RecursoNoEncontradoException("El servicio con ID " + servicioId + " no existe"));
            
            // Verificamos si el servicio está disponible
            if (!servicio.getEstado()) {
                throw new RuntimeException("El servicio '" + servicio.getNombre() + "' no está disponible");
            }
            
            // Hacemos la relación entre cita y servicio
            CitaServicio citaServicio = new CitaServicio();

            citaServicio.setCita(cita);
            citaServicio.setServicio(servicio);
            citaServicio.setTotalPagar(servicio.getPrecio());
            citaServicio.setDuracion(servicio.getDuracion());

            citaServicioRepository.save(citaServicio);
        }
        return citaRepository.save(cita);
    }*/
}