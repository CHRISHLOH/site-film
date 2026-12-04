package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.domain.model.provider.ProviderPerson;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawPersonData;
import com.sitefilm.etl.infrastructure.provider.tmdb.client.RateLimitedTmdbClient;
import com.sitefilm.etl.infrastructure.provider.tmdb.mapper.TmdbPersonMapper;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonDetailsResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TmdbPersonAdapterTest {

    private final RateLimitedTmdbClient tmdbClient = mock(RateLimitedTmdbClient.class);
    private final TmdbPersonMapper mapper = mock(TmdbPersonMapper.class);
    private final FailedRecordRecorder recorder = mock(FailedRecordRecorder.class);

    @Test
    void failedPersonDoesNotBreakOthers() {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            TmdbPersonAdapter adapter = new TmdbPersonAdapter(tmdbClient, executor, mapper, recorder);
            PersonDetailsResponseDto okDto = mock(PersonDetailsResponseDto.class);
            when(tmdbClient.loadPersonDetails(1L))
                    .thenThrow(new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR));
            when(tmdbClient.loadPersonDetails(2L)).thenReturn(okDto);
            when(mapper.castMapping(List.of(okDto))).thenReturn(List.of(mock(RawPersonData.class)));

            List<ProviderPerson> result = adapter.fetchPersons(List.of(1L, 2L));

            assertThat(result).hasSize(1);
            verify(recorder).record(any());
        }
    }
}
