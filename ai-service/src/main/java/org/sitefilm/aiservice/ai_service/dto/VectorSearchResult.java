package org.sitefilm.aiservice.ai_service.dto;

public record VectorSearchResult(String id, String content, String metadataJson, Double similarity) {
}
