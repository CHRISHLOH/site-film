package org.sitefilm.aiservice.ai_service.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class PgVectorUtils {

    public static String toVectorLiteral(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(embedding[i]);
        }
        return sb.append("]").toString();
    }

    public static String extractTitle(ObjectMapper mapper, String metadataJson) {
        try {
            JsonNode node = mapper.readTree(metadataJson);
            return node.path("title").asText("Неизвестно");
        } catch (Exception e) {
            return "Неизвестно";
        }
    }
}
