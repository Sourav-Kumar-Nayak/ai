package com.sourav.aipoweredocument_intelligence_system_using_rag.ingestion.scraper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlerIngestionSource {

    private final JsoupWebsiteScraper scraper;

    public List<Document> crawl(String startUrl) {
        Set<String> visited = new HashSet<>();
        Stack<CrawlNode> stack = new Stack<>();
        List<Document> allResults = new ArrayList<>();

        String domainHost = getHost(startUrl);
        String baseDomain = domainHost.replace("www.", "");
        stack.push(new CrawlNode(normalize(startUrl), 0));

        while (!stack.isEmpty()) {
            CrawlNode node = stack.pop();

            if (!visited.add(node.url) || isNonHtml(node.url)) continue;

            try {
                log.info("Crawling [{}]: {}", visited.size(), node.url);

                // Request links via metadata so we can find the next pages
                List<Document> docs = scraper.scrape(node.url, true);

                if (docs.isEmpty()) continue;

                // 1. Extract links from the first document for crawling logic
                Document firstDoc = docs.get(0);
                @SuppressWarnings("unchecked")
                List<String> links = (List<String>) firstDoc.getMetadata().get("discoveredLinks");

                // 2. CLEANUP: Remove links from metadata so they aren't stored in Vector Store
                for (Document doc : docs) {
                    doc.getMetadata().remove("discoveredLinks");
                }

                // 3. Add cleaned documents to the result list
                allResults.addAll(docs);

                // 4. Handle Link Discovery for the stack
                if (links != null) {
                    for (String link : links) {
                        String cleanLink = normalize(link);
                        if (isValid(cleanLink, baseDomain, visited)) {
                            stack.push(new CrawlNode(cleanLink, node.depth + 1));
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Failed to scrape URL: {}", node.url, e);
            }
        }

        log.info("Crawl complete. Total pages ingested: {}", allResults.size());
        return allResults;
    }

    private boolean isNonHtml(String url) {
        String lowerUrl = url.toLowerCase();
        return lowerUrl.endsWith(".pdf") || lowerUrl.endsWith(".jpg") ||
                lowerUrl.endsWith(".png") || lowerUrl.endsWith(".zip") ||
                lowerUrl.endsWith(".gif");
    }

    private boolean isValid(String url, String base, Set<String> visited) {
        try {
            if (url.isEmpty()) return false;
            String host = new URI(url).getHost();
            // Basic safety: must be same domain, not visited, and not a file
            return host != null && host.contains(base) && !visited.contains(url) && !isNonHtml(url);
        } catch (Exception e) {
            return false;
        }
    }

    private String getHost(String url) {
        try {
            return new URI(url).getHost();
        } catch (Exception e) {
            return "";
        }
    }

    private String normalize(String url) {
        if (url == null) return "";
        url = url.split("#")[0];
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private record CrawlNode(String url, int depth) {}
}