package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.provider.tmdb.client.RateLimitedTmdbClient;
import com.sitefilm.etl.infrastructure.provider.tmdb.mapper.TmdbSeriesMapper;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.TmdbSeriesValidator;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;

import java.util.concurrent.ExecutorService;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TmdbSeriesAdapterTest {

    private final RateLimitedTmdbClient client = mock(RateLimitedTmdbClient.class);
    private final FailedRecordRecorder recorder = mock(FailedRecordRecorder.class);
    private final TmdbSeriesAdapter adapter = new TmdbSeriesAdapter(
            client, mock(TmdbSeriesMapper.class), mock(TmdbSeriesValidator.class),
            mock(ExecutorService.class), recorder);

    @Test
    void httpErrorIsRecordedAndRethrown() {
        HttpServerErrorException failure = new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR);
        when(client.loadSeriesDetails(1399L)).thenThrow(failure);

        assertThatThrownBy(() -> adapter.fetchDetails(1399L)).isSameAs(failure);

        verify(recorder).record(any());
    }

    @Test
    void nullResponseIsRecordedAndRethrown() {
        when(client.loadSeriesDetails(1399L)).thenReturn(null);

        assertThatThrownBy(() -> adapter.fetchDetails(1399L)).isInstanceOf(ContentValidationException.class);

        verify(recorder).record(any());
    }
}
