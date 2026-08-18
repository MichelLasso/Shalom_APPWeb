package com.shalom.negocio.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.shalom.negocio.dto.CitaRequest;
import com.shalom.negocio.dto.CitaResponse;
import com.shalom.negocio.dto.ServicioCitaResponse;
import com.shalom.negocio.entity.Cita;
import com.shalom.negocio.entity.CitaServicio;
import com.shalom.negocio.entity.Configuracion;
import com.shalom.negocio.entity.Servicio;
import com.shalom.negocio.entity.Usuario;
import com.shalom.negocio.enums.DiaSemana;
import com.shalom.negocio.enums.EstadoCita;
import com.shalom.negocio.enums.EstadoPago;
import com.shalom.negocio.exception.CitaEnDiaDescansoException;
import com.shalom.negocio.exception.CitaFueraHorarioException;
import com.shalom.negocio.exception.EstadoCitaInvalidoException;
import com.shalom.negocio.exception.FechaCitaInvalidaException;
import com.shalom.negocio.exception.HorarioCitaNoDisponibleException;
import com.shalom.negocio.exception.RecursoNoEncontradoException;
import com.shalom.negocio.exception.ServicioNoDisponibleException;
import com.shalom.negocio.repository.CitaRepository;
import com.shalom.negocio.repository.CitaServicioRepository;
import com.shalom.negocio.repository.ConfiguracionRepository;
import com.shalom.negocio.repository.DiaDescansoRepository;
import com.shalom.negocio.repository.HorarioRepository;
import com.shalom.negocio.repository.ServicioRepository;
import com.shalom.negocio.repository.UsuarioRepository;

@Service
public class CitaService {

        private final CitaRepository citaRepository;
        private final CitaServicioRepository citaServicioRepository;
        private final ServicioRepository servicioRepository;
        private final HorarioRepository horarioRepository;
        private final DiaDescansoRepository diaDescansoRepository;
        private final ConfiguracionRepository configuracionRepository;
        private final UsuarioRepository usuarioRepository;

        public CitaService(
                CitaRepository citaRepository,
                CitaServicioRepository citaServicioRepository,
                ServicioRepository servicioRepository,
                HorarioRepository horarioRepository,
                DiaDescansoRepository diaDescansoRepository,
                ConfiguracionRepository configuracionRepository,
                UsuarioRepository usuarioRepository ) {

                this.citaRepository = citaRepository;
                this.citaServicioRepository = citaServicioRepository;
                this.servicioRepository = servicioRepository;
                this.horarioRepository = horarioRepository;
                this.diaDescansoRepository = diaDescansoRepository;
                this.configuracionRepository = configuracionRepository;
                this.usuarioRepository = usuarioRepository;
        }

        // Crear una cita
        public CitaResponse guardar(CitaRequest request, Integer usuarioId) {

                // Buscar el usuario que está creando la cita
                Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(() ->
                new RecursoNoEncontradoException("El usuario con ID " + usuarioId + " no existe"));

                Cita cita = new Cita();

                cita.setFechaCita(request.getFechaCita());
                cita.setHoraInicio(request.getHoraInicio());

                cita.setEstado(EstadoCita.PENDIENTE);
                cita.setEstadoPago(EstadoPago.PENDIENTE);

                cita.setObservaciones(request.getObservaciones());
                cita.setUsuario(usuario);

                // Variables para calcular la duración y el precio total
                int duracionTotal = 0;
                BigDecimal totalPagar = BigDecimal.ZERO;

                // Verificar y procesar los servicios seleccionados
                for (Integer servicioId : request.getServiciosIds()) {

                        Servicio servicio = servicioRepository.findById(servicioId).orElseThrow(() ->
                                new RecursoNoEncontradoException("El servicio con ID " + servicioId + " no existe"));

                        // Verificar que el servicio esté disponible
                        if (!servicio.getEstado()) {
                                throw new ServicioNoDisponibleException( "El servicio '" + servicio.getNombre() + "' no está disponible");
                        }

                        // Acumular duración y precio
                        duracionTotal += servicio.getDuracion();
                        totalPagar = totalPagar.add(servicio.getPrecio());
                }

                // Calcular automáticamente la hora de finalización
                LocalTime horaFin = request.getHoraInicio().plusMinutes(duracionTotal);

                cita.setHoraFin(horaFin);

                // Obtener el día de la semana de la fecha seleccionada
                DiaSemana diaSemana = switch (request.getFechaCita().getDayOfWeek()) {

                        case MONDAY -> DiaSemana.LUNES;
                        case TUESDAY -> DiaSemana.MARTES;
                        case WEDNESDAY -> DiaSemana.MIERCOLES;
                        case THURSDAY -> DiaSemana.JUEVES;
                        case FRIDAY -> DiaSemana.VIERNES;
                        case SATURDAY -> DiaSemana.SABADO;
                        case SUNDAY -> DiaSemana.DOMINGO;
                };

                // Verificar si la fecha corresponde a un período de descanso
                if (diaDescansoRepository.existeDescansoEnFecha(request.getFechaCita())) {
                        throw new CitaEnDiaDescansoException("No se pueden agendar citas en un día de descanso");
                }

                // Verificar que toda la cita esté dentro del horario laboral
                horarioRepository
                        .findByDiaSemanaAndActivoTrueAndHoraInicioLessThanEqualAndHoraFinGreaterThanEqual(
                                diaSemana,
                                request.getHoraInicio(),
                                horaFin
                        ).orElseThrow(() -> new CitaFueraHorarioException("La cita se encuentra fuera del horario de atención"));

                // Obtener la configuración del negocio
                Configuracion configuracion = configuracionRepository
                        .findFirstByOrderByIdAsc()
                        .orElseThrow(() ->
                                new RecursoNoEncontradoException("No existe la configuración del negocio"));

                // Obtener el tiempo adicional entre citas
                int duracionEntreCitas = configuracion.getDuracionEntreCitas();

                // Agregar el tiempo de espera después de la cita
                LocalTime horaFinConEspera = horaFin.plusMinutes(duracionEntreCitas);

                // Verificar si existe otra cita que se cruce con el horario solicitado
                boolean citaSolapada =
                        citaRepository.existsByFechaCitaAndHoraInicioLessThanAndHoraFinGreaterThan(
                                request.getFechaCita(),
                                horaFinConEspera,
                                request.getHoraInicio()
                        );

                if (citaSolapada) {
                        throw new HorarioCitaNoDisponibleException("El horario seleccionado ya está ocupado por otra cita");
                }

                // Guardar la cita
                Cita guardada = citaRepository.save(cita);

                // Crear el detalle de cada servicio
                for (Integer servicioId : request.getServiciosIds()) {

                        Servicio servicio = servicioRepository.findById(servicioId).orElseThrow(() ->
                                new RecursoNoEncontradoException("El servicio con ID " + servicioId + " no existe"));

                        CitaServicio citaServicio = new CitaServicio();

                        citaServicio.setCita(guardada);
                        citaServicio.setServicio(servicio);
                        citaServicio.setTotalPagar(servicio.getPrecio());
                        citaServicio.setDuracion(servicio.getDuracion());

                        citaServicioRepository.save(citaServicio);
                }

                return convertirRespuesta(guardada);
        }

        // Convertir Entity a Response DTO
        private CitaResponse convertirRespuesta(Cita cita) {

                CitaResponse response = new CitaResponse();

                response.setId(cita.getId());
                response.setFechaCita(cita.getFechaCita());
                response.setHoraInicio(cita.getHoraInicio());
                response.setHoraFin(cita.getHoraFin());

                response.setEstado(cita.getEstado().name());
                response.setEstadoPago(cita.getEstadoPago().name());

                response.setObservaciones(cita.getObservaciones());

                // Identificador del cliente
                if (cita.getUsuario() != null) {
                        response.setUsuarioId(cita.getUsuario().getId());
                }

                // Obtener los servicios asociados a la cita
                List<CitaServicio> citaServicios = citaServicioRepository.findByCitaId(cita.getId());

                List<ServicioCitaResponse> servicios = citaServicios.stream()
                        .map(citaServicio -> {

                        ServicioCitaResponse servicioResponse =
                                new ServicioCitaResponse();

                        servicioResponse.setServicioId(
                                citaServicio.getServicio().getId()
                        );

                        servicioResponse.setNombre(
                                citaServicio.getServicio().getNombre()
                        );

                        servicioResponse.setPrecio(
                                citaServicio.getServicio().getPrecio()
                        );

                        servicioResponse.setDuracion(
                                citaServicio.getDuracion()
                        );

                        servicioResponse.setTotalPagar(
                                citaServicio.getTotalPagar()
                        );

                        return servicioResponse;
                })
                .toList();

                response.setServicios(servicios);

                // Calcular el total de la cita
                BigDecimal totalPagar = citaServicios.stream()
                        .map(CitaServicio::getTotalPagar)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                response.setTotalPagar(totalPagar);

                return response;
        }
        // Obtener todas las citas
        public List<CitaResponse> listar() {

                // Obtener todas las citas registradas
                List<Cita> citas = citaRepository.findAll();

                // Convertir cada entidad a Response DTO
                return citas.stream()
                        .map(this::convertirRespuesta)
                        .toList();
        }

        // Obtener una cita por su ID
        public CitaResponse obtenerPorId(Integer id) {

                // Buscar la cita
                Cita cita = citaRepository.findById(id)
                        .orElseThrow(() -> new RecursoNoEncontradoException("La cita con ID " + id + " no existe"));

                // Convertir a Response DTO
                return convertirRespuesta(cita);
        }

        // Aceptar una cita
        public CitaResponse aceptar(Integer id) {

                Cita cita = citaRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("La cita con ID " + id + " no existe"));

                // Solo se pueden aceptar citas pendientes
                if (cita.getEstado() != EstadoCita.PENDIENTE) {
                        throw new EstadoCitaInvalidoException("Solo se pueden aceptar citas que estén pendientes");
                }

                cita.setEstado(EstadoCita.ACEPTADA);

                Cita actualizada = citaRepository.save(cita);

                return convertirRespuesta(actualizada);
        }

        // Rechazar una cita
        public CitaResponse rechazar(Integer id) {

                Cita cita = citaRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("La cita con ID " + id + " no existe"));

                // Solo se pueden rechazar citas pendientes
                if (cita.getEstado() != EstadoCita.PENDIENTE) {
                        throw new EstadoCitaInvalidoException("Solo se pueden rechazar citas que estén pendientes");
                }

                cita.setEstado(EstadoCita.RECHAZADA);

                Cita actualizada = citaRepository.save(cita);

                return convertirRespuesta(actualizada);
        }

        // Cancelar una cita
        public CitaResponse cancelar(Integer id) {

                // Buscar la cita
                Cita cita = citaRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("La cita con ID " + id + " no existe"));

                // Verificar que la cita pueda ser cancelada
                if (cita.getEstado() != EstadoCita.PENDIENTE && cita.getEstado() != EstadoCita.ACEPTADA) {

                throw new EstadoCitaInvalidoException(
                        "La cita no puede ser cancelada porque su estado actual es "+ cita.getEstado());
                }

                cita.setEstado(EstadoCita.CANCELADA);

                Cita actualizada = citaRepository.save(cita);

                return convertirRespuesta(actualizada);
        }

        // Marcar una cita como no asistida
        public CitaResponse marcarNoAsistio(Integer id) {

                // Buscar la cita
                Cita cita = citaRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException("La cita con ID " + id + " no existe"));

                // Solo una cita aceptada puede marcarse como no asistida
                if (cita.getEstado() != EstadoCita.ACEPTADA) {

                        throw new EstadoCitaInvalidoException("Solo se pueden marcar como no asistidas las citas aceptadas");
                }

                // Cambiar el estado
                cita.setEstado(EstadoCita.NO_ASISTIO);

                Cita actualizada = citaRepository.save(cita);

                return convertirRespuesta(actualizada);
        }

        // Reprogramar una cita
        public CitaResponse reprogramar(
                Integer id,
                LocalDate nuevaFecha,
                LocalTime nuevaHoraInicio) {

                // Buscar la cita
                Cita cita = citaRepository.findById(id).orElseThrow(() ->
                        new RecursoNoEncontradoException("La cita con ID " + id + " no existe"));

                // Solo se pueden reprogramar citas pendientes o aceptadas
                if (cita.getEstado() != EstadoCita.PENDIENTE && cita.getEstado() != EstadoCita.ACEPTADA) {

                        throw new EstadoCitaInvalidoException("La cita no puede ser reprogramada porque su estado actual es " + cita.getEstado());
                }

                // La nueva fecha no puede ser anterior a hoy
                if (nuevaFecha.isBefore(LocalDate.now())) { 
                        throw new FechaCitaInvalidaException("La nueva fecha no puede ser anterior a la fecha actual");
                }

                // Obtener el día de la semana
                DiaSemana diaSemana = switch (nuevaFecha.getDayOfWeek()) {
                        case MONDAY -> DiaSemana.LUNES;
                        case TUESDAY -> DiaSemana.MARTES;
                        case WEDNESDAY -> DiaSemana.MIERCOLES;
                        case THURSDAY -> DiaSemana.JUEVES;
                        case FRIDAY -> DiaSemana.VIERNES;
                        case SATURDAY -> DiaSemana.SABADO;
                        case SUNDAY -> DiaSemana.DOMINGO;
                };

                // Verificar que la nueva fecha no sea un día de descanso
                if (diaDescansoRepository.existeDescansoEnFecha(nuevaFecha)) {
                        throw new CitaEnDiaDescansoException("No se pueden reprogramar citas en un día de descanso");
                }

                // Obtener la duración de los servicios de la cita
                int duracionTotal = citaServicioRepository
                        .findByCitaId(cita.getId())
                        .stream()
                        .mapToInt(CitaServicio::getDuracion)
                        .sum();

                // Calcular la nueva hora de finalización
                LocalTime nuevaHoraFin = nuevaHoraInicio.plusMinutes(duracionTotal);

                // Verificar que la cita esté dentro del horario laboral
                horarioRepository
                        .findByDiaSemanaAndActivoTrueAndHoraInicioLessThanEqualAndHoraFinGreaterThanEqual(
                                diaSemana,
                                nuevaHoraInicio,
                                nuevaHoraFin
                        )
                        .orElseThrow(() ->
                                new CitaFueraHorarioException("La nueva hora está fuera del horario de atención"));

                // Obtener configuración del negocio
                Configuracion configuracion = configuracionRepository
                        .findFirstByOrderByIdAsc()
                        .orElseThrow(() -> new RecursoNoEncontradoException("No existe la configuración del negocio"));

                // Obtener tiempo entre citas
                int duracionEntreCitas =
                        configuracion.getDuracionEntreCitas();

                // Agregar tiempo de espera
                LocalTime nuevaHoraFinConEspera = nuevaHoraFin.plusMinutes(duracionEntreCitas);

                // Verificar si se cruza con otra cita
                boolean citaSolapada =
                        citaRepository
                                .existsByFechaCitaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                                        nuevaFecha,
                                        nuevaHoraFinConEspera,
                                        nuevaHoraInicio,
                                        id
                                );

                if (citaSolapada) {
                        throw new HorarioCitaNoDisponibleException("El nuevo horario seleccionado ya está ocupado por otra cita");
                }

                // Actualizar fecha y horario
                cita.setFechaCita(nuevaFecha);
                cita.setHoraInicio(nuevaHoraInicio);
                cita.setHoraFin(nuevaHoraFin);

                // La nueva fecha/hora debe ser aprobada nuevamente
                cita.setEstado(EstadoCita.PENDIENTE);

                Cita actualizada = citaRepository.save(cita);

                return convertirRespuesta(actualizada);
        }
}