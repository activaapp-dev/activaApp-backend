package com.activaapp.habito.repository;

import com.activaapp.habito.entity.RegistroHabito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RegistroHabitoRepository extends JpaRepository<RegistroHabito, Long> {

    Optional<RegistroHabito> findByHabitoIdAndFecha(Long habitoId, LocalDate fecha);

    @Query("SELECT r.habito.id FROM RegistroHabito r WHERE r.usuario.id = :usuarioId AND r.fecha = :fecha AND r.cumplido = true")
    List<Long> findHabitoIdsCumplidosByUsuarioIdAndFecha(@Param("usuarioId") Long usuarioId,
                                                         @Param("fecha") LocalDate fecha);

    @Query("SELECT r FROM RegistroHabito r WHERE r.habito.id = :habitoId AND r.usuario.id = :usuarioId AND r.fecha BETWEEN :desde AND :hasta ORDER BY r.fecha ASC")
    List<RegistroHabito> findByHabitoIdAndUsuarioIdAndFechaBetween(@Param("habitoId") Long habitoId,
                                                                   @Param("usuarioId") Long usuarioId,
                                                                   @Param("desde") LocalDate desde,
                                                                   @Param("hasta") LocalDate hasta);
}
