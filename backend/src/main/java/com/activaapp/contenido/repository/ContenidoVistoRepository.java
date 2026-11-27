package com.activaapp.contenido.repository;

import com.activaapp.contenido.entity.ContenidoVisto;
import com.activaapp.contenido.entity.ContenidoVistoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ContenidoVistoRepository extends JpaRepository<ContenidoVisto, ContenidoVistoId> {

    @Query("select c.contenidoId from ContenidoVisto c "
            + "where c.usuarioId = :usuarioId and c.favorito = true")
    List<String> findContenidoIdsByUsuarioIdAndFavoritoTrue(@Param("usuarioId") Long usuarioId);

    @Query("select c.contenidoId from ContenidoVisto c "
            + "where c.usuarioId = :usuarioId and c.vistoEn is not null")
    List<String> findContenidoIdsByUsuarioIdAndVistoEnIsNotNull(@Param("usuarioId") Long usuarioId);
}
