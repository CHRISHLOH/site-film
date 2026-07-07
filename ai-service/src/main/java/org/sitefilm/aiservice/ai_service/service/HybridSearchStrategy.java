package org.sitefilm.aiservice.ai_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.sitefilm.aiservice.ai_service.dto.QueryAnalysisDto;
import org.sitefilm.aiservice.ai_service.dto.ShortMovieInformation;
import org.sitefilm.aiservice.ai_service.repository.VectorStoreJdbcRepository;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HybridSearchStrategy implements SearchStrategy {

    private final VectorStoreJdbcRepository repository;
    private final EmbeddingModel embeddingModel;
    private final ObjectMapper objectMapper;

    public HybridSearchStrategy(VectorStoreJdbcRepository repository,
                                 EmbeddingModel embeddingModel,
                                 ObjectMapper objectMapper) {
        this.repository = repository;
        this.embeddingModel = embeddingModel;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<ShortMovieInformation> searchMovie(QueryAnalysisDto query) {
        float[] embedding = embeddingModel.embed(query.getPlotSummary());
        String genre = (query.getGenres() == null || query.getGenres().isEmpty())
                ? null : query.getGenres().get(0);

        return repository.findSimilarWithFilters(
                        PgVectorUtils.toVectorLiteral(embedding),
                        genre, query.getMinRating(), query.getMaxRating(), 5)
                .stream()
                .map(r -> new ShortMovieInformation(r.id(),
                        PgVectorUtils.extractTitle(objectMapper, r.metadataJson())))
                .toList();
    }
}
