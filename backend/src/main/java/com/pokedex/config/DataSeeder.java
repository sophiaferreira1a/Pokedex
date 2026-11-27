package com.pokedex.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
@ConditionalOnBean(MongoTemplate.class)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final MongoTemplate mongoTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    public DataSeeder(MongoTemplate mongoTemplate, ObjectMapper objectMapper) {
        this.mongoTemplate = mongoTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!seedEnabled) {
            log.info("Seed desabilitado por configuração (app.seed.enabled=false)");
            return;
        }

        seedCollection("types", "seed/types.json");
        seedCollection("pokemons", "seed/pokemons.json");
        seedCollection("trainers", "seed/trainers.json");
    }

    private void seedCollection(String collection, String classpathLocation) throws IOException {
        if (mongoTemplate.getCollection(collection).countDocuments() > 0) {
            log.info("Coleção '{}' já populada; seed ignorado.", collection);
            return;
        }

        List<Map<String, Object>> rows = readJson(classpathLocation);
        List<Document> documents = rows.stream().map(Document::new).toList();
        mongoTemplate.getCollection(collection).insertMany(documents);
        log.info("Coleção '{}' populada com {} documentos.", collection, documents.size());
    }

    private List<Map<String, Object>> readJson(String classpathLocation) throws IOException {
        ClassPathResource resource = new ClassPathResource(classpathLocation);
        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, new TypeReference<List<Map<String, Object>>>() {
            });
        }
    }
}
