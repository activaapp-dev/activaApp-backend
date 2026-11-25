package com.activaapp.habito.repository;

import com.activaapp.habito.entity.Habito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HabitoRepository extends JpaRepository<Habito, Long> {

    @Query("SELECT h FROM Habito h WHERE h.usuario.id = :usuarioId AND h.eliminadoEn IS NULL ORDER BY h.createdAt DESC")
    List<Habito> findActivosByUsuarioId(@Param("usuarioId") Long usuarioId);

    @Query("SELECT h FROM Habito h WHERE h.id = :id AND h.usuario.id = :usuarioId")
    Optional<Habito> findByIdAndUsuarioId(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    @Query("SELECT h FROM Habito h WHERE h.id = :id AND h.usuario.id = :usuarioId AND h.eliminadoEn IS NULL")
    Optional<Habito> findActivoByIdAndUsuarioId(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    @Query("SELECT COUNT(h) > 0 FROM Habito h WHERE h.usuario.id = :usuarioId AND h.nombreNormalizado = :nombreNormalizado AND h.eliminadoEn IS NULL")
    boolean existsActivoByUsuarioIdAndNombreNormalizado(@Param("usuarioId") Long usuarioId,
                                                         @Param("nombreNormalizado") String nombreNormalizado);

    @Query("SELECT COUNT(h) > 0 FROM Habito h WHERE h.usuario.id = :usuarioId AND h.nombreNormalizado = :nombreNormalizado AND h.eliminadoEn IS NULL AND h.id <> :id")
    boolean existsOtroActivoByUsuarioIdAndNombreNormalizado(@Param("usuarioId") Long usuarioId,
                                                             @Param("nombreNormalizado") String nombreNormalizado,
                                                             @Param("id") Long id);
}
