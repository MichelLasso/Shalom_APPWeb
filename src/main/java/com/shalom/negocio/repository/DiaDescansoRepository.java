package com.shalom.negocio.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shalom.negocio.entity.DiaDescanso;

@Repository
public interface DiaDescansoRepository extends JpaRepository<DiaDescanso, Integer>{
    
    // Verificar si existe un período de descanso que se cruce con otro
    boolean existsByFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
            LocalDate fechaFin,
            LocalDate fechaInicio
    );

    // Verificar solapamiento al actualizar, excluyendo el registro actual
    boolean existsByFechaInicioLessThanEqualAndFechaFinGreaterThanEqualAndIdNot(
            LocalDate fechaFin,
            LocalDate fechaInicio,
            Integer id
    );
}
