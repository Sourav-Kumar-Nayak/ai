package com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.pipeline;


import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.processor.ChunkingService;
import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.processor.DocumentNormalizer;
import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.reader.JsonDocumentReader;
import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.reader.PayloadDocumentReader;
import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.reader.PdfDocumentReader;
import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.scraper.CrawlerIngestionSource;
import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.scraper.JsoupWebsiteScraper;
import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.utils.IngestionDto;
import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.utils.SourceType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class IngestionPipeline {

    private final DocumentNormalizer normalizer;
    private final ChunkingService chunker;
    private final VectorStore vectorStore;
    private final JsoupWebsiteScraper scraper;
    private final CrawlerIngestionSource crawler;

    public IngestionDto.IngestionResult ingest(IngestionDto.IngestionPayload payload) {

        UUID documentId = UUID.randomUUID();
        SourceType sourceType = payload.sourceType();
        String sourceId = payload.sourceId();
        List<Document> docs = readDocuments(payload);
        docs.forEach(doc -> {
            var metadata = doc.getMetadata();
            metadata.put("documentId", documentId);
            metadata.put("sourceType", sourceType);
            if (!metadata.containsKey("sourceId")) {
                metadata.put("sourceId", sourceId);
            }
            metadata.put("version", 1);
            metadata.put("roleScope", payload.roleScope());
            metadata.put("ingestedAt", Instant.now().toString());
        });
        docs = normalizer.normalize(docs);
        List<Document> chunks = chunker.chunk(docs);

        vectorStore.add(chunks);
         log.info("Stored In vectorDB chunk size: {}",chunks.size());

        return new IngestionDto.IngestionResult(documentId, chunks.size(),"SUCCESS",
                "Document processed and stored successfully",
                java.time.Instant.now());
    }

    private List<Document> readDocuments(IngestionDto.IngestionPayload payload) {

        switch (payload.sourceType()) {

            case PDF -> {
                DocumentReader reader = new PdfDocumentReader(payload.sourceId());
                return reader.read();
            }

            case JSON -> {
                DocumentReader reader = new JsonDocumentReader(payload.sourceId());
                return reader.read();
            }

            case WEBSITE -> {
                return scraper.scrape(payload.sourceId());
            }

            case CRAWL_WEBSITE -> {
                return crawler.crawl(payload.sourceId());
            }

            default -> {
                DocumentReader reader = new PayloadDocumentReader(payload);
                return reader.read();
            }
        }
    }
}