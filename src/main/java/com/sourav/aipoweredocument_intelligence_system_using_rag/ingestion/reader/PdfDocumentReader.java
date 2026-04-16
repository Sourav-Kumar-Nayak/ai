package com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.reader;

import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PdfDocumentReader implements DocumentReader {

    private final Resource resource;
    private final String sourceId;

    public PdfDocumentReader(Resource resource, String sourceId) {
        this.resource = resource;
        this.sourceId = sourceId;
    }

    // Helper constructor to handle URLs directly
    public PdfDocumentReader(String url) {
        try {
            this.resource = new UrlResource(url);
            this.sourceId = url;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid PDF URL: " + url, e);
        }
    }

    @Override
    public List<Document> get() {
        // PagePdfDocumentReader can take any Spring Resource (UrlResource, FileSystemResource, etc.)
        PagePdfDocumentReader reader = new PagePdfDocumentReader(this.resource);

        List<Document> docs = reader.read();

        docs.forEach(doc -> {
            Map<String, Object> metadata = new HashMap<>(doc.getMetadata());

            metadata.put("sourceType", "PDF");
            metadata.put("sourceId", sourceId);
            metadata.put("size", doc.getText() != null ? doc.getText().length() : 0);

            // Safer title extraction
            String title = sourceId.contains("/")
                    ? sourceId.substring(sourceId.lastIndexOf("/") + 1)
                    : sourceId;

            metadata.put("title", title);
            metadata.put("ingestedAt", Instant.now().toString());

            doc.getMetadata().putAll(metadata);
        });

        return docs;
    }
}