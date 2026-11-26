package com.activaapp.contenido.repository;

import com.activaapp.contenido.entity.Microcontenido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.Optional;

public interface MicrocontenidoRepository extends MongoRepository<Microcontenido, String> {

    Page<Microcontenido> findByActivoTrueAndVisibleEstudiantesTrue(Pageable pageable);

    Page<Microcontenido> findByActivoTrueAndVisibleEstudiantesTrueAndCategoriaId(
            String categoriaId, Pageable pageable);

    Optional<Microcontenido> findByIdAndActivoTrueAndVisibleEstudiantesTrue(String id);

    @Query("{'$text': {'$search': ?0}, 'activo': true, 'visible_estudiantes': true}")
    Page<Microcontenido> buscarPorTexto(String q, Pageable pageable);

    @Query("{'$text': {'$search': ?0}, 'activo': true, 'visible_estudiantes': true, 'categoria_id': ?1}")
    Page<Microcontenido> buscarPorTextoYCategoria(String q, String categoriaId, Pageable pageable);
}
