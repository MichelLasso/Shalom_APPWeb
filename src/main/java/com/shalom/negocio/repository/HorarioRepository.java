package com.shalom.negocio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shalom.negocio.entity.Horario;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Integer>{

}
