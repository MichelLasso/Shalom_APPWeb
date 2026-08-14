package com.shalom.negocio.repository;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shalom.negocio.entity.Cita;

public interface CitaRepository extends JpaRepository<Cita, Integer> {

        // Verificar si existe una cita que se cruce con el horario solicitado
        boolean existsByFechaCitaAndHoraInicioLessThanAndHoraFinGreaterThan(
                LocalDate fechaCita,
                LocalTime horaFin,
                LocalTime horaInicio
        );

        // Verificar solapamiento al actualizar, excluyendo la cita actual
        boolean existsByFechaCitaAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                LocalDate fechaCita,
                LocalTime horaFin,
                LocalTime horaInicio,
                Integer id
        );
}