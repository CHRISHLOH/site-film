package com.sitefilm.etl.application.collector;

import com.sitefilm.etl.application.collector.dto.PersonTransferTranslation;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.person.DataPersonTranslation;
import com.sitefilm.etl.domain.model.translations.TranslationContentType;
import com.sitefilm.etl.domain.model.translations.TranslationProcess;
import com.sitefilm.etl.infrastructure.persistense.translation.TranslationsRepositoryAdapter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MissingTranslationProcessor {

    private final MissingTranslationCollector missingTranslationCollector;
    private final TranslationsRepositoryAdapter translationsRepositoryAdapter;

    public MissingTranslationProcessor(MissingTranslationCollector missingTranslationCollector, TranslationsRepositoryAdapter translationsRepositoryAdapter) {
        this.missingTranslationCollector = missingTranslationCollector;
        this.translationsRepositoryAdapter = translationsRepositoryAdapter;
    }

    public void saveMissingContentTranslations(List<DataContentTranslation> contentTranslations, Long contentId) {
        saveMissingTranslations(contentTranslations, contentId, TranslationContentType.CONTENT);
    }

    public void saveMissingSeasonTranslations(List<DataContentTranslation> seasonTranslations, Long seasonId) {
        saveMissingTranslations(seasonTranslations, seasonId, TranslationContentType.SEASON);
    }

    public void saveMissingEpisodeTranslations(List<DataContentTranslation> episodeTranslations, Long episodeId) {
        saveMissingTranslations(episodeTranslations, episodeId, TranslationContentType.EPISODE);
    }

    private void saveMissingTranslations(List<DataContentTranslation> translations, Long entityId, TranslationContentType contentType) {
        List<DataContentTranslatableField> translatableFields = translations.stream().map(DataContentTranslatableField::new).toList();
        List<TranslationProcess> tp = missingTranslationCollector.collectMissingTranslations(translatableFields, entityId, contentType);
        if (!tp.isEmpty()) {
            translationsRepositoryAdapter.saveProcess(tp);
        }
    }

    public void saveMissingPersonTranslations(List<PersonTransferTranslation> persons) {
        List<TranslationProcess> tp = persons.stream()
                .flatMap(p -> {
                    List<DataPersonTranslatableField> fields =
                            p.personTranslations().stream()
                                    .map(DataPersonTranslatableField::new)
                                    .toList();
                    return missingTranslationCollector
                            .collectMissingTranslations(
                                    fields,
                                    p.personId(),
                                    TranslationContentType.PERSON
                            ).stream();
                })
                .toList();
        if(!tp.isEmpty()){
            translationsRepositoryAdapter.saveProcess(tp);
        }
    }
}
