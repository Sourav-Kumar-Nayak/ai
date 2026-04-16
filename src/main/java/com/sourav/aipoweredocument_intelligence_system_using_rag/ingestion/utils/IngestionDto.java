package com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.utils;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class IngestionDto {

    /**
     * Represents raw content to be ingested into the vector store.
     */
    public record IngestionPayload(

            SourceType sourceType,      // FILE, WEBSITE, API, KAFKA
            String sourceId,        // filename, URL, messageId
            String roleScope,       // ADMIN, USER, PUBLIC
            String content,         // raw text
            Map<String, Object> metadata

    ) {}

    /**
     * Represents result after ingestion completes.
     */
    public record IngestionResult(

            UUID documentId,
            int chunksStored,
            String status,              // 🔥 NEW
            String message,             // 🔥 NEW
            Instant processedAt         // 🔥 NEW

    ) {}
}
