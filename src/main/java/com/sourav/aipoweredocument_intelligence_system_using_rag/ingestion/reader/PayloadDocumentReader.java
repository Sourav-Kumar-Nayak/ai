package com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.reader;


import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.utils.IngestionDto;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PayloadDocumentReader implements DocumentReader {

    private final IngestionDto.IngestionPayload payload;

    public PayloadDocumentReader(IngestionDto.IngestionPayload payload) {
        this.payload = payload;
    }

    @Override
    public List<Document> get() {

        Map<String,Object> metadata = new HashMap<>();

        if(payload.metadata()!=null)
            metadata.putAll(payload.metadata());

        metadata.put("sourceType",payload.sourceType());
        metadata.put("sourceId",payload.sourceId());
        metadata.put("roleScope",payload.roleScope());

        Document doc =
                new Document(payload.content(),metadata);

        return List.of(doc);
    }
}