package com.shalom.negocio.repository;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shalom.negocio.entity.Cita;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Integer>{
    boolean existsByFechaCitaAndHoraInicioLessThanAndHoraFinGreaterThan(
        LocalDate fechaCita,
        LocalTime horaFin,
        LocalTime horaInicio
    );
}
