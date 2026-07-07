package org.sitefilm.aiservice.ai_service.repository;

import org.sitefilm.aiservice.ai_service.dto.VectorSearchResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class VectorStoreJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    public VectorStoreJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<VectorSearchResult> findByMetadataFilters(
            String genre, String actor, String director, String country,
            BigDecimal minRating, BigDecimal maxRating, int limit) {

        String sql = """
            SELECT vs.id::text AS id,
                   vs.content AS content,
                   vs.metadata::text AS metadata_json,
                   NULL AS similarity
            FROM ai_service.vector_store vs
            WHERE (? IS NULL OR vs.metadata->>'genre' ILIKE '%' || ? || '%')
              AND (? IS NULL OR vs.metadata->>'actors' ILIKE '%' || ? || '%')
              AND (? IS NULL OR vs.metadata->>'director' ILIKE '%' || ? || '%')
              AND (? IS NULL OR vs.metadata->>'country' ILIKE '%' || ? || '%')
              AND (? IS NULL OR NULLIF(vs.metadata->>'rating','')::numeric >= ?)
              AND (? IS NULL OR NULLIF(vs.metadata->>'rating','')::numeric <= ?)
            LIMIT ?
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new VectorSearchResult(
                        rs.getString("id"), rs.getString("content"),
                        rs.getString("metadata_json"), null),
                genre, genre, actor, actor, director, director, country, country,
                minRating, minRating, maxRating, maxRating, limit);
    }

    public List<VectorSearchResult> findSimilarWithFilters(
            String embeddingLiteral, String genre, BigDecimal minRating,
            BigDecimal maxRating, int limit) {

        String sql = """
            SELECT vs.id::text AS id,
                   vs.content AS content,
                   vs.metadata::text AS metadata_json,
                   1 - (vs.embedding <=> CAST(? AS vector)) AS similarity
            FROM ai_service.vector_store vs
            WHERE (? IS NULL OR vs.metadata->>'genre' ILIKE '%' || ? || '%')
              AND (? IS NULL OR NULLIF(vs.metadata->>'rating','')::numeric >= ?)
              AND (? IS NULL OR NULLIF(vs.metadata->>'rating','')::numeric <= ?)
            ORDER BY similarity DESC
            LIMIT ?
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new VectorSearchResult(
                        rs.getString("id"), rs.getString("content"),
                        rs.getString("metadata_json"), rs.getDouble("similarity")),
                embeddingLiteral, genre, genre, minRating, minRating,
                maxRating, maxRating, limit);
    }
}
