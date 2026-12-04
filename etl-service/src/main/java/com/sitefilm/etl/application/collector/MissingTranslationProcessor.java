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

    public List<TranslationProcess> collectMissingSeasonTranslations(List<DataContentTranslation> seasonTranslations, Long seasonId) {
        return collectMissingTranslations(seasonTranslations, seasonId, TranslationContentType.SEASON);
    }

    public List<TranslationProcess> collectMissingEpisodeTranslations(List<DataContentTranslation> episodeTranslations, Long episodeId) {
        return collectMissingTranslations(episodeTranslations, episodeId, TranslationContentType.EPISODE);
    }

    public void saveProcesses(List<TranslationProcess> processes) {
        if (!processes.isEmpty()) {
            translationsRepositoryAdapter.saveProcess(processes);
        }
    }

    private void saveMissingTranslations(List<DataContentTranslation> translations, Long entityId, TranslationContentType contentType) {
        saveProcesses(collectMissingTranslations(translations, entityId, contentType));
    }

    private List<TranslationProcess> collectMissingTranslations(List<DataContentTranslation> translations, Long entityId, TranslationContentType contentType) {
        List<DataContentTranslatableField> translatableFields = translations.stream().map(DataContentTranslatableField::new).toList();
        return missingTranslationCollector.collectMissingTranslations(translatableFields, entityId, contentType);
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
