package com.sourav.aipoweredocument_intelligence_system_using_rag;


import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.pipeline.IngestionPipeline;
import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.utils.IngestionDto;
import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.utils.SourceType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Slf4j
public class IngestionService {

    private final IngestionPipeline ingestionPipeline;

    /* ---------- WEBSITE INGEST ---------- */

    public IngestionDto.IngestionResult ingestWebsite(
            String url,
            boolean deepCrawl,
            String roleScope
    ) {

        SourceType sourceType = deepCrawl ? SourceType.CRAWL_WEBSITE : SourceType.WEBSITE;

        log.info("Website ingestion started: {} deepCrawl={}", url, deepCrawl);

        IngestionDto.IngestionPayload payload =
                new IngestionDto.IngestionPayload(
                        sourceType,
                        url,
                        roleScope,
                        null,
                        Map.of()
                );

        return ingestionPipeline.ingest(payload);
    }

    /* ---------- FILE INGEST ---------- */

    public IngestionDto.IngestionResult ingestFile(
            MultipartFile file,
            String roleScope
    ) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }

        String fileName = file.getOriginalFilename();
        SourceType sourceType = resolveFileType(fileName);

        log.info("File ingestion started: {}", fileName);

        try {

            // ================= PDF HANDLING =================
            if (sourceType == SourceType.PDF) {

                Path tempFile = null;

                try {
                    tempFile = Files.createTempFile("upload-", ".pdf");
                    Files.write(tempFile, file.getBytes());
                    String fileUrl = tempFile.toUri().toString();
                    log.info("Temp PDF created: {}", fileUrl);
                    IngestionDto.IngestionPayload payload =
                            new IngestionDto.IngestionPayload(
                                    sourceType,
                                    fileUrl,
                                    roleScope,
                                    null,
                                    Map.of(
                                            "originalFileName", fileName,
                                            "size", file.getSize()
                                    )
                            );

                    return ingestionPipeline.ingest(payload);

                } finally {
                    if (tempFile != null) {
                        try {
                            Files.deleteIfExists(tempFile);
                            log.info("Temp file deleted: {}", tempFile);
                        } catch (Exception e) {
                            log.warn("Failed to delete temp file: {}", tempFile);
                        }
                    }
                }
            }

            // ================= JSON / TEXT =================
            String content = new String(file.getBytes());

            if (content.isBlank()) {
                throw new RuntimeException("File content is empty");
            }

            IngestionDto.IngestionPayload payload =
                    new IngestionDto.IngestionPayload(
                            sourceType,
                            fileName,
                            roleScope,
                            content,
                            Map.of(
                                    "length", content.length(),
                                    "originalFileName", fileName
                            )
                    );

            return ingestionPipeline.ingest(payload);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to process file: " + e.getMessage(), e);
        }
    }

    private SourceType resolveFileType(String fileName) {

        if (fileName == null)
            throw new IllegalArgumentException("Invalid file name");

        String lower = fileName.toLowerCase();

        if (lower.endsWith(".pdf"))
            return SourceType.PDF;

        if (lower.endsWith(".json"))
            return SourceType.JSON;

        throw new IllegalArgumentException(
                "Unsupported file type. Only PDF and JSON files are allowed.");
    }
}