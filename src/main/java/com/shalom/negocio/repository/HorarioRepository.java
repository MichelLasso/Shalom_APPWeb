package com.shalom.negocio.repository;

import java.time.LocalTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shalom.negocio.entity.Horario;
import com.shalom.negocio.enums.DiaSemana;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Integer>{
    
        // Verificar si existe otro horario activo que se cruce,
        // excluyendo el horario que se está actualizando
        boolean existsByDiaSemanaAndActivoTrueAndHoraInicioLessThanAndHoraFinGreaterThanAndIdNot(
                DiaSemana diaSemana,
                LocalTime horaFin,
                LocalTime horaInicio,
                Integer id
        );

        // Verificar si existe un horario activo que se cruce con otro
        boolean existsByDiaSemanaAndActivoTrueAndHoraInicioLessThanAndHoraFinGreaterThan(
                DiaSemana diaSemana,
                LocalTime horaFin,
                LocalTime horaInicio
        );

        Optional<Horario> findByDiaSemanaAndActivoTrueAndHoraInicioLessThanEqualAndHoraFinGreaterThanEqual(
                DiaSemana diaSemana,
                LocalTime horaInicio,
                LocalTime horaFin
        );
}
