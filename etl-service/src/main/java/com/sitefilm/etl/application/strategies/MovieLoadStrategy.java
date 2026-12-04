package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.model.enums.LoadContentType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MovieLoadStrategy extends AbstractTmdbLoadStrategy {

    public MovieLoadStrategy(
            FetchContent fetchContent,
            PersistContent persistContent,
            FetchPersons fetchPersons,
            PersistPerson persistPersons,
            PersistRelationships persistRelationships) {
        super(List.of(fetchContent, persistContent, fetchPersons, persistPersons, persistRelationships));
    }

    @Override
    public LoadContentType supportedContentType() {
        return LoadContentType.TMDB_MOVIE;
    }
}
