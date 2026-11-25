package com.activaapp.habito.repository;

import com.activaapp.habito.entity.HabitoProgramacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface HabitoProgramacionRepository extends JpaRepository<HabitoProgramacion, Long> {

    @Query("SELECT p FROM HabitoProgramacion p WHERE p.habito.id = :habitoId AND p.vigenteHasta IS NULL")
    Optional<HabitoProgramacion> findVigenteByHabitoId(@Param("habitoId") Long habitoId);
}
