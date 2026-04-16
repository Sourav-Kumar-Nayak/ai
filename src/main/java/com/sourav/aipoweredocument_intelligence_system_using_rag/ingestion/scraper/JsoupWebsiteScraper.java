package com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.scraper;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class JsoupWebsiteScraper {

    private static final int TIMEOUT_MS = 30000;
    private static final int MAX_CONTENT_CHARS = 8000;

    /**
     * Default scrape method used by single-page ingestion.
     * Keeps metadata clean by not including discovered links.
     */
    public List<Document> scrape(String url) {
        return scrape(url, false);
    }

    /**
     * Extended scrape method.
     * @param includeLinksInMetadata if true, the 'discoveredLinks' list is added to metadata.
     */
    public List<Document> scrape(String url, boolean includeLinksInMetadata) {
        validateUrl(url);

        try {
            org.jsoup.nodes.Document html = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0 Safari/537.36")
                    .timeout(TIMEOUT_MS)
                    .followRedirects(true)
                    .get();

            // 1. Extract links (always needed for the Crawler logic internally)
            List<String> links = new ArrayList<>();

            for (Element link : html.select("a[href]")) {
                String absUrl = link.attr("abs:href");
                String linkText = link.text().trim().toLowerCase(); // Normalize text to lowercase
                String urlLower = absUrl.toLowerCase();             // Normalize URL to lowercase

                // Check if "odia" or "hindi" appears in the text OR the URL
                boolean isTargetLang = linkText.contains("odia") || linkText.contains("hindi")
                        || urlLower.contains("odia") || urlLower.contains("hindi");

                if (!absUrl.isBlank() && !isTargetLang) {
                    links.add(absUrl);
                }
            }

            // 2. Clean HTML for text extraction
            html.select("script, style, nav, footer, header, aside, noscript").remove();
            String text = truncate(html.body().text());

            // 3. Prepare Metadata
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("sourceType", "WEBSITE");
            metadata.put("sourceId", html.location());
            metadata.put("title", html.title());
            metadata.put("ingestedAt", Instant.now().toString());

            // Only attach links to metadata if explicitly requested (e.g., by the Crawler)
            if (includeLinksInMetadata) {
                metadata.put("discoveredLinks", links);
            }

            return List.of(new Document(text, metadata));

        } catch (Exception e) {
            log.error("Failed to scrape: {}", url, e);
            return List.of();
        }
    }

    private void validateUrl(String url) {
        try {
            URI uri = new URI(url);
            if (!uri.getScheme().startsWith("http")) throw new Exception();
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid URL: " + url);
        }
    }

    private String truncate(String content) {
        if (content == null) return "";
        return (content.length() > MAX_CONTENT_CHARS)
                ? content.substring(0, MAX_CONTENT_CHARS) + "\n\n[Truncated]" : content;
    }
}