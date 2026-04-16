package com.sourav.aipoweredocument_intelligence_system_using_rag;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class VectorStoreConfig {

    private final DataSource dataSource;
    private final EmbeddingModel embeddingModel;

    public VectorStoreConfig(DataSource dataSource,
                             EmbeddingModel embeddingModel) {
        this.dataSource = dataSource;
        this.embeddingModel = embeddingModel;
    }

    @Bean
    public JdbcTemplate jdbcTemplate() {
        return new JdbcTemplate(dataSource);
    }

    @Primary
    @Bean(name = "documentVectorStore")
    public VectorStore documentVectorStore(JdbcTemplate jdbcTemplate) {

        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("ai_document_vectors")
                .dimensions(768)
                .initializeSchema(false)
                .build();
    }
}