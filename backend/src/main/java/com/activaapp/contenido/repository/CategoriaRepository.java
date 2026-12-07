package com.activaapp.contenido.repository;

import com.activaapp.contenido.entity.Categoria;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CategoriaRepository extends MongoRepository<Categoria, String> {

    boolean existsByIdCategoriaAndActivoTrue(String idCategoria);
}
