package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentStatus;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ContentMapperTest {

    private final ContentMapper mapper = new ContentMapper();

    @Test
    void movieContent_mapsAllFields() {
        MovieDetails details = new MovieDetails(10_000_000L, 50_000_000L, (short) 120,
                java.time.LocalDate.of(2020, 1, 1));
        ProviderContent data = new ProviderContent("Original", ContentType.MOVIE,
                ContentStatus.RELEASED, 550L, Source.TMDB, null, "/poster.jpg",
                java.util.List.of(), details, java.util.List.of(),
                java.util.Set.of(), java.util.Set.of(), null);

        Content result = mapper.aggregateToDomain(data);

        assertThat(result.getOriginalTitle()).isEqualTo("Original");
        assertThat(result.getContentType()).isEqualTo(ContentType.MOVIE);
        assertThat(result.getStatus()).isEqualTo(ContentStatus.RELEASED);
        assertThat(result.getExternalId()).isEqualTo(550L);
        assertThat(result.getSource()).isEqualTo(Source.TMDB);
        assertThat(result.getPosterUrl()).isEqualTo("/poster.jpg");
        assertThat(result.getDetails()).isSameAs(details);
        assertThat(result.getTranslations()).isEmpty();
    }

    @Test
    void seriesContent_mapsSeriesDetails() {
        SeriesDetails details = new SeriesDetails(8, 73, null, null, null, null, null,
                java.util.List.of());
        ProviderContent data = new ProviderContent("Original", ContentType.SERIES,
                ContentStatus.RETURNING_SERIES, 1399L, Source.TMDB, null, "/poster.jpg",
                java.util.List.of(), details, java.util.List.of(),
                java.util.Set.of(), java.util.Set.of(), null);

        Content result = mapper.aggregateToDomain(data);

        assertThat(result.getContentType()).isEqualTo(ContentType.SERIES);
        assertThat(result.getStatus()).isEqualTo(ContentStatus.RETURNING_SERIES);
        assertThat(result.getDetails()).isSameAs(details);
    }

    @Test
    void nullCollections_defaultToEmpty() {
        ProviderContent data = new ProviderContent("Title", ContentType.MOVIE,
                ContentStatus.RELEASED, 1L, Source.TMDB, null, null,
                java.util.List.of(), new MovieDetails(null, null, null, null),
                null, null, null, null);

        Content result = mapper.aggregateToDomain(data);

        assertThat(result.getGenres()).isEmpty();
        assertThat(result.getCountries()).isEmpty();
        assertThat(result.getSpokenLanguages()).isEmpty();
        assertThat(result.getTranslations()).isEmpty();
    }
}
