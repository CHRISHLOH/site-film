package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.provider.tmdb.client.RateLimitedTmdbClient;
import com.sitefilm.etl.infrastructure.provider.tmdb.mapper.TmdbMovieMapper;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.TmdbMovieValidator;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TmdbMovieAdapterTest {

    private final RateLimitedTmdbClient client = mock(RateLimitedTmdbClient.class);
    private final FailedRecordRecorder recorder = mock(FailedRecordRecorder.class);
    private final TmdbMovieAdapter adapter = new TmdbMovieAdapter(
            client, mock(TmdbMovieMapper.class), mock(TmdbMovieValidator.class), recorder);

    @Test
    void httpErrorIsRecordedAndRethrown() {
        HttpServerErrorException failure = new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR);
        when(client.loadMovieDetails(550L)).thenThrow(failure);

        assertThatThrownBy(() -> adapter.fetchDetails(550L)).isSameAs(failure);

        verify(recorder).record(any());
    }
}
