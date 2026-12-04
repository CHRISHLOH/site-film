package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.model.enums.LoadContentType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SeriesLoadStrategy extends AbstractTmdbLoadStrategy {

    public SeriesLoadStrategy(
            FetchContent fetchContent,
            PersistContent persistContent,
            FetchPersons fetchPersons,
            PersistPerson persistPerson,
            PersistEpisodeRelationships persistEpisodeRelationships,
            PersistRelationships persistRelationships) {
        super(List.of(
                fetchContent,
                persistContent,
                fetchPersons,
                persistPerson,
                persistEpisodeRelationships,
                persistRelationships
        ));
    }

    @Override
    public LoadContentType supportedContentType() {
        return LoadContentType.TMDB_SERIES;
    }
}
