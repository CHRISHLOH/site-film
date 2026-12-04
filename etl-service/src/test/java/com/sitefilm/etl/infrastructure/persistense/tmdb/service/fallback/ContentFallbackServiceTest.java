package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.port.repository.ContentRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.BatchFallbackHelper;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ContentFallbackServiceTest {

    private final ContentRepositoryPort contentRepository = mock(ContentRepositoryPort.class);
    private final FailedRecordRecorder recorder = mock(FailedRecordRecorder.class);
    private final ContentFallbackService service = new ContentFallbackService(
            contentRepository, recorder, mock(FailedRecordFactory.class),
            mock(ContentTranslationFallbackService.class), mock(BatchFallbackHelper.class));

    @Test
    void recordsFailureAndRethrows() {
        Content content = new Content();
        DataAccessResourceFailureException failure = new DataAccessResourceFailureException("db down");
        when(contentRepository.saveContent(content)).thenThrow(failure);

        assertThatThrownBy(() -> service.saveContentSafely(content)).isSameAs(failure);

        verify(recorder).record(any());
    }
}
