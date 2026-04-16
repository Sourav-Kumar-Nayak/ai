package com.sourav.aipoweredocument_intelligence_system_using_rag;


import com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.utils.IngestionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/ingest")
@RequiredArgsConstructor
@Slf4j
public class IngestionController {

    private final IngestionService ingestionService;

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("IngestionController working");
    }


    @PostMapping(value = "/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> ingestFile(
            @RequestParam MultipartFile file,
            @RequestParam(defaultValue = "PUBLIC") String roleScope
    ) {
        try {
            var result = ingestionService.ingestFile(file, roleScope);

            return ResponseEntity.accepted().body(
                    new IngestionDto.IngestionResult(
                            result.documentId(),
                            result.chunksStored(),
                            "SUCCESS",
                            "Document processed and stored successfully",
                            java.time.Instant.now()
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    new IngestionDto.IngestionResult(
                            null,
                            0,
                            "FAILED",
                            "Invalid PDF or input provided",
                            java.time.Instant.now()
                    )
            );
        }
    }

    /* ---------- WEBSITE INGEST ---------- */

    @PostMapping("/website")
    public ResponseEntity<IngestionDto.IngestionResult> ingestWebsite(
            @RequestParam String url,
            @RequestParam(defaultValue = "false") boolean deepCrawl,
            @RequestParam(defaultValue = "PUBLIC") String roleScope
    ) {

        var result =
                ingestionService.ingestWebsite(url, deepCrawl, roleScope);

        return ResponseEntity.accepted().body(result);
    }
}