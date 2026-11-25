package com.activaapp.recordatorio.repository;

import com.activaapp.recordatorio.entity.Recordatorio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecordatorioRepository extends JpaRepository<Recordatorio, Long> {

    List<Recordatorio> findByUsuarioId(Long usuarioId);

    List<Recordatorio> findByUsuarioIdAndHabitoId(Long usuarioId, Long habitoId);

    List<Recordatorio> findByUsuarioIdAndHabitoIdAndActivoTrue(Long usuarioId, Long habitoId);

    List<Recordatorio> findByActivoTrueOrderByHoraAscIdAsc();

    Optional<Recordatorio> findByIdAndUsuarioId(Long id, Long usuarioId);
}
