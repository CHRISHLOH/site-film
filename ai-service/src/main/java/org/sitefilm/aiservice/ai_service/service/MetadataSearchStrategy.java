package org.sitefilm.aiservice.ai_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.sitefilm.aiservice.ai_service.dto.QueryAnalysisDto;
import org.sitefilm.aiservice.ai_service.dto.ShortMovieInformation;
import org.sitefilm.aiservice.ai_service.repository.VectorStoreJdbcRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MetadataSearchStrategy implements SearchStrategy {

    private final VectorStoreJdbcRepository repository;
    private final ObjectMapper objectMapper;

    public MetadataSearchStrategy(VectorStoreJdbcRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<ShortMovieInformation> searchMovie(QueryAnalysisDto query) {
        String genre = firstOrNull(query.getGenres());
        String actor = firstOrNull(query.getActors());
        String director = firstOrNull(query.getDirectors());

        return repository.findByMetadataFilters(
                        genre, actor, director, query.getCountry(),
                        query.getMinRating(), query.getMaxRating(), 5)
                .stream()
                .map(r -> new ShortMovieInformation(r.id(),
                        PgVectorUtils.extractTitle(objectMapper, r.metadataJson())))
                .toList();
    }

    private String firstOrNull(List<String> list) {
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }
}
