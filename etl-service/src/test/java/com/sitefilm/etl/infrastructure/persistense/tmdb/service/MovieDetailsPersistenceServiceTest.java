package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback.MovieDetailsFallbackService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MovieDetailsPersistenceServiceTest {

    private final MovieDetailsFallbackService fallbackService = mock(MovieDetailsFallbackService.class);
    private final FailedRecordRecorder recorder = mock(FailedRecordRecorder.class);
    private final MovieDetailsPersistenceService service =
            new MovieDetailsPersistenceService(fallbackService, recorder, mock(FailedRecordFactory.class));

    private final MovieDetails details = new MovieDetails(null, null, null, null);

    @Test
    void integrityViolationIsRecordedWithoutRethrow() {
        doThrow(new DataIntegrityViolationException("fk violation"))
                .when(fallbackService).persistMovieDetails(details, 1L);

        assertThatCode(() -> service.saveDetails(details, 1L, 550L)).doesNotThrowAnyException();

        verify(recorder).record(any());
    }

    @Test
    void unexpectedDataAccessErrorIsRecordedAndRethrown() {
        DataAccessResourceFailureException failure = new DataAccessResourceFailureException("db down");
        doThrow(failure).when(fallbackService).persistMovieDetails(details, 1L);

        assertThatThrownBy(() -> service.saveDetails(details, 1L, 550L)).isSameAs(failure);

        verify(recorder).record(any());
    }
}
