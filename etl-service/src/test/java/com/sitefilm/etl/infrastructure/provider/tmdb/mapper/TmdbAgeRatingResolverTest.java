package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.enums.AgeRating;
import com.sitefilm.etl.domain.port.repository.AgeRatingRepositoryPort;
import com.sitefilm.etl.domain.port.repository.FailedRecordRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TmdbAgeRatingResolverTest {

    private final AgeRatingRepositoryPort ageRatingRepository = mock(AgeRatingRepositoryPort.class);
    private final FailedRecordRepositoryPort failedRecordsRepository = mock(FailedRecordRepositoryPort.class);
    private final TmdbAgeRatingResolver resolver = new TmdbAgeRatingResolver(
            ageRatingRepository, failedRecordsRepository, mock(FailedRecordFactory.class));

    @Test
    void notRatedIdMapsToEnumConstant() {
        assertThat(AgeRating.getById((short) 6)).isEqualTo(AgeRating.NOT_RATED);
    }

    @Test
    void notRatedKeyResolvesWithoutFailedRecord() {
        when(ageRatingRepository.resolveId(Source.TMDB, "US:NR")).thenReturn((short) 6);
        Map<String, String> certs = new LinkedHashMap<>();
        certs.put("US", "NR");

        AgeRating result = resolver.resolve(550L, certs, Set.of());

        assertThat(result).isEqualTo(AgeRating.NOT_RATED);
        verify(failedRecordsRepository, never()).saveFailedRecord(any());
    }

    @Test
    void unknownCandidateIsNotRecordedWhenLaterCandidateResolves() {
        when(ageRatingRepository.resolveId(Source.TMDB, "US:XYZ")).thenReturn(null);
        when(ageRatingRepository.resolveId(Source.TMDB, "FR:U")).thenReturn((short) 3);
        Map<String, String> certs = new LinkedHashMap<>();
        certs.put("US", "XYZ");
        certs.put("FR", "U");

        AgeRating result = resolver.resolve(550L, certs, Set.of("FR"));

        assertThat(result).isEqualTo(AgeRating.TWELVE_PLUS);
        verify(failedRecordsRepository, never()).saveFailedRecord(any());
    }

    @Test
    void allUnknownCandidatesAreRecordedWhenNothingResolves() {
        when(ageRatingRepository.resolveId(eq(Source.TMDB), anyString())).thenReturn(null);
        Map<String, String> certs = new LinkedHashMap<>();
        certs.put("US", "XYZ");
        certs.put("FR", "ZZZ");

        AgeRating result = resolver.resolve(550L, certs, Set.of());

        assertThat(result).isNull();
        verify(failedRecordsRepository, times(2)).saveFailedRecord(any());
    }
}
