package com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.processor;


import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChunkingService {

    private final TokenTextSplitter splitter =
            new TokenTextSplitter();

    public List<Document> chunk(List<Document> docs){

        List<Document> chunks = docs.parallelStream()
                .flatMap(d -> splitter.apply(List.of(d)).stream())
                .toList();

        int index = 0;

        for(Document chunk : chunks){
            chunk.getMetadata().put("chunkIndex", index++);
        }

        return chunks;
    }
}