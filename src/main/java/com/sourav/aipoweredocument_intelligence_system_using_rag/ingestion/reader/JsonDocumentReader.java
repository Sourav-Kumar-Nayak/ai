package com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.reader;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonDocumentReader implements DocumentReader {

    private final String filePath;

    public JsonDocumentReader(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<Document> get() {

        try {

            ObjectMapper mapper = new ObjectMapper();

            List<Map<String, Object>> data =
                    mapper.readValue(new File(filePath), List.class);

            List<Document> docs = new ArrayList<>();

            for (Map<String, Object> item : data) {

                String content = "";

                if (item.containsKey("content")) {
                    content = item.get("content").toString();
                } else if (item.containsKey("text")) {
                    content = item.get("text").toString();
                } else {
                    content = item.toString();
                }

                Map<String, Object> metadata = new HashMap<>(item);

                metadata.put("sourceType", "JSON");
                metadata.put("sourceId", filePath);

                Document doc =
                        new Document(content, metadata);

                docs.add(doc);
            }

            return docs;

        } catch (Exception e) {
            throw new RuntimeException("JSON ingestion failed", e);
        }
    }
}