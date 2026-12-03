package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.model.failed.Stage;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContentReferencesResolverTest {

    private static final long CONTENT_EXTERNAL_ID = 550L;

    @Mock
    private DictionaryRegistry registry;

    @Mock
    private FailedRecordsRepository failedRecordsRepository;

    @Mock
    private FailedRecordFactory failedRecordFactory;

    private ContentReferencesResolver resolver;

    @BeforeEach
    void setUp() {
        resolver = new ContentReferencesResolver(registry, failedRecordsRepository, failedRecordFactory);
    }

    @Test
    void knownOriginalLanguage_setsCanonicalId() {
        Language canonical = new Language((short) 5, "en", Map.of("en-US", "English"));
        when(registry.getLanguage(any())).thenReturn(canonical);

        Content result = resolver.resolveReferences(content(), List.of(), Set.of(), Set.of(), "en");

        assertThat(result.getOriginalLanguageId()).isEqualTo((short) 5);
        verifyNoInteractions(failedRecordsRepository, failedRecordFactory);
    }

    @Test
    void unknownOriginalLanguage_writesFailedRecordAndSetsNull() {
        when(registry.getLanguage(any())).thenReturn(null);
        FailedRecord record = new FailedRecord(null, EntityType.CONTENT, CONTENT_EXTERNAL_ID, Stage.DICTIONARY,
                "UnknownDictionaryKey", "нет маппинга", "{}", null);
        when(failedRecordFactory.getUnknownDictionaryKeyFailedRecord(
                EntityType.CONTENT, CONTENT_EXTERNAL_ID, DictionaryType.LANGUAGE, "xx")).thenReturn(record);

        Content result = resolver.resolveReferences(content(), List.of(), Set.of(), Set.of(), "xx");

        assertThat(result.getOriginalLanguageId()).isNull();
        verify(failedRecordsRepository).saveFailedRecord(record);
        verifyNoMoreInteractions(failedRecordsRepository, failedRecordFactory);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void nullOrBlankOriginalLanguage_setsNullWithoutFailedRecord(String iso) {
        Content result = resolver.resolveReferences(content(), List.of(), Set.of(), Set.of(), iso);

        assertThat(result.getOriginalLanguageId()).isNull();
        verifyNoInteractions(registry, failedRecordsRepository, failedRecordFactory);
    }

    private static Content content() {
        return Content.builder()
                .externalId(CONTENT_EXTERNAL_ID)
                .build();
    }
}
