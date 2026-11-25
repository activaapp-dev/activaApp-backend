package com.activaapp.common.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.data.mongodb.core.index.TextIndexDefinition;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.mongo.indexes-enabled", havingValue = "true", matchIfMissing = true)
public class MongoIndexConfig {

    private static final Logger log = LoggerFactory.getLogger(MongoIndexConfig.class);
    private static final String COLLECTION = "microcontenidos";
    private static final String CATEGORIAS_COLLECTION = "categorias";

    private final MongoTemplate mongoTemplate;

    public MongoIndexConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void createIndexes() {
        try {
            IndexOperations indexOps = mongoTemplate.indexOps(COLLECTION);
            indexOps.ensureIndex(new Index()
                    .on("activo", Sort.Direction.ASC)
                    .on("visible_estudiantes", Sort.Direction.ASC)
                    .on("categoria_id", Sort.Direction.ASC)
                    .on("publicado_en", Sort.Direction.DESC));
            indexOps.ensureIndex(new Index()
                    .on("activo", Sort.Direction.ASC)
                    .on("visible_estudiantes", Sort.Direction.ASC)
                    .on("tipo", Sort.Direction.ASC)
                    .on("publicado_en", Sort.Direction.DESC));
            TextIndexDefinition textIndex = new TextIndexDefinition.TextIndexDefinitionBuilder()
                    .onField("titulo")
                    .onField("cuerpo")
                    .build();
            indexOps.ensureIndex(textIndex);

            IndexOperations categoriaIndexOps = mongoTemplate.indexOps(CATEGORIAS_COLLECTION);
            categoriaIndexOps.ensureIndex(new Index().on("id_categoria", Sort.Direction.ASC).unique());
            categoriaIndexOps.ensureIndex(new Index()
                    .on("activo", Sort.Direction.ASC)
                    .on("orden", Sort.Direction.ASC));
            log.info("Índices de MongoDB verificados para {} y {}", COLLECTION, CATEGORIAS_COLLECTION);
        } catch (Exception ex) {
            log.warn("No se pudieron crear los índices de MongoDB: {}", ex.getMessage());
        }
    }
}
