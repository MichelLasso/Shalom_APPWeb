package com.shalom.negocio.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shalom.negocio.entity.DiaDescanso;

@Repository
public interface DiaDescansoRepository extends JpaRepository<DiaDescanso, Integer>{

}
