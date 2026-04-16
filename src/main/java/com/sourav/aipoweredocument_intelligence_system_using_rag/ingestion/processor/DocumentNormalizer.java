package com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.processor;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentNormalizer {

    public List<Document> normalize(List<Document> docs){

        return docs.stream()
                .map(doc -> {

                    assert doc.getText() != null;
                    String clean = doc.getText()
                            .replaceAll("\\s+"," ")
                            .trim();

                    return new Document(clean, doc.getMetadata());

                })
                .toList();
    }
}