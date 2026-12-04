package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.port.repository.ContentStatusRepositoryPort;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawContentData;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.ValidatedMovie;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TmdbMovieMapperTest {

    private final ContentStatusRepositoryPort contentStatusRepository = mock(ContentStatusRepositoryPort.class);
    private final TmdbAgeRatingResolver ageRatingResolver = mock(TmdbAgeRatingResolver.class);
    private final TmdbMovieMapper mapper = new TmdbMovieMapper(
            new ContentTranslationMovieMapper(new LocaleRegistry()),
            contentStatusRepository,
            ageRatingResolver);

    @Test
    void keepsOriginalTitleAndEnTranslationSeparate() {
        when(contentStatusRepository.resolveId(Source.TMDB, "Released")).thenReturn((short) 1);
        ValidatedMovie movie = new ValidatedMovie(
                496243L, "기생충", "Parasite", "Overview", "Released",
                List.of(), null, null, null, null,
                Set.of(), Set.of(), null, null, null, null, "ko");

        RawContentData raw = mapper.fetchDetails(movie);

        assertThat(raw.originalTitle()).isEqualTo("기생충");
        DataContentTranslation enTranslation = raw.translations().stream()
                .filter(t -> DBIso.ISO_EN.getCode().equals(t.locale()))
                .findFirst()
                .orElseThrow();
        assertThat(enTranslation.title()).isEqualTo("Parasite");
    }
}
