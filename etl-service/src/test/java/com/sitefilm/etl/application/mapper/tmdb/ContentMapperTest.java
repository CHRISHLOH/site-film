package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ContentMapperTest {

    private final ContentMapper mapper = new ContentMapper();

    @Test
    void movieContent_mapsAllFields() {
        MovieDetails details = new MovieDetails(10_000_000L, 50_000_000L, (short) 120,
                java.time.LocalDate.of(2020, 1, 1));
        Content result = mapper.aggregateToDomain(content(ContentType.MOVIE, (short) 7, 550L,
                "/poster.jpg", details));

        assertThat(result.getOriginalTitle()).isEqualTo("Original");
        assertThat(result.getContentType()).isEqualTo(ContentType.MOVIE);
        assertThat(result.getStatusId()).isEqualTo((short) 7);
        assertThat(result.getExternalId()).isEqualTo(550L);
        assertThat(result.getSource()).isEqualTo(Source.TMDB);
        assertThat(result.getPosterUrl()).isEqualTo("/poster.jpg");
        assertThat(result.getDetails()).isSameAs(details);
    }

    @Test
    void seriesContent_mapsSeriesDetails() {
        SeriesDetails details = new SeriesDetails(8, 73, null, null, null, null, null, List.of());
        Content result = mapper.aggregateToDomain(content(ContentType.SERIES, (short) 10, 1399L,
                "/poster.jpg", details));

        assertThat(result.getContentType()).isEqualTo(ContentType.SERIES);
        assertThat(result.getStatusId()).isEqualTo((short) 10);
    }

    @Test
    void nullCollections_defaultToEmpty() {
        Content result = mapper.aggregateToDomain(content(ContentType.MOVIE, (short) 7, 1L, null,
                new MovieDetails(null, null, null, null)));

        assertThat(result.getGenres()).isEmpty();
        assertThat(result.getCountries()).isEmpty();
        assertThat(result.getSpokenLanguages()).isEmpty();
        assertThat(result.getTranslations()).isEmpty();
    }

    private static ProviderContent content(ContentType type, Short statusId, Long externalId,
                                            String posterUrl, com.sitefilm.etl.domain.model.content.Details details) {
        return new ProviderContent("Original", type, statusId, externalId, Source.TMDB,
                null, posterUrl, List.of(), details, List.of(), Set.of(), Set.of(), null);
    }
}
