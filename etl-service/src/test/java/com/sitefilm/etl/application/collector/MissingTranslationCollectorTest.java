package com.sitefilm.etl.application.collector;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.translations.TranslationContentType;
import com.sitefilm.etl.domain.model.translations.TranslationProcess;
import com.sitefilm.etl.domain.model.translations.TranslationStatus;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MissingTranslationCollectorTest {

    private MissingTranslationCollector collector;

    @BeforeEach
    void setUp() {
        collector = new MissingTranslationCollector(new LocaleRegistry());
    }

    @Test
    void allFieldsPresent_noProcesses() {
        List<TranslatableFieldProvider> translations = List.of(
                en("The Title", "The Description"),
                ru("Название", "Описание")
        );

        List<TranslationProcess> result = collector.collectMissingTranslations(
                translations, 1L, TranslationContentType.CONTENT);

        assertThat(result).isEmpty();
    }

    @Test
    void nullFieldsWithOriginal_generatesRaw() {
        List<TranslatableFieldProvider> translations = List.of(
                en("The Title", "The Description"),
                ru(null, null)
        );

        List<TranslationProcess> result = collector.collectMissingTranslations(
                translations, 2L, TranslationContentType.SEASON);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(p ->
                p.getTranslationStatus() == TranslationStatus.RAW
                        && p.getContentId().equals(2L)
                        && p.getContentType() == TranslationContentType.SEASON
        );
    }

    @Test
    void nullTitleWithOriginal_titleRaw() {
        List<TranslatableFieldProvider> translations = List.of(
                en("Title", "Desc"),
                ru(null, "Описание")
        );

        List<TranslationProcess> result = collector.collectMissingTranslations(
                translations, 3L, TranslationContentType.CONTENT);

        assertThat(result).hasSize(1);
        TranslationProcess tp = result.getFirst();
        assertThat(tp.getTranslationStatus()).isEqualTo(TranslationStatus.RAW);
        assertThat(tp.getFieldName()).isEqualTo("title");
    }

    @Test
    void nullFieldsNoOriginal_generatesNull() {
        List<TranslatableFieldProvider> translations = List.of(
                en(null, null)
        );

        List<TranslationProcess> result = collector.collectMissingTranslations(
                translations, 4L, TranslationContentType.EPISODE);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(p ->
                p.getTranslationStatus() == TranslationStatus.NULL
                        && p.getContentId().equals(4L)
                        && p.getContentType() == TranslationContentType.EPISODE
        );
    }

    @Test
    void enMissingFallback_noOriginal_allNull() {
        List<TranslatableFieldProvider> translations = List.of(
                ru("Название", "Описание"),
                fr()
        );

        List<TranslationProcess> result = collector.collectMissingTranslations(
                translations, 5L, TranslationContentType.CONTENT);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(p ->
                p.getTranslationStatus() == TranslationStatus.NULL
        );
    }

    @Test
    void absentLocales_ignored() {
        List<TranslatableFieldProvider> translations = List.of(
                en("Title", "Desc")
        );

        List<TranslationProcess> result = collector.collectMissingTranslations(
                translations, 6L, TranslationContentType.CONTENT);

        assertThat(result).isEmpty();
    }

    private static DataContentTranslatableField en(String title, String description) {
        return field(DBIso.ISO_EN.getCode(), title, description);
    }

    private static DataContentTranslatableField ru(String title, String description) {
        return field(DBIso.ISO_RU.getCode(), title, description);
    }

    private static DataContentTranslatableField fr() {
        return field(DBIso.ISO_FR.getCode(), null, null);
    }

    private static DataContentTranslatableField field(String locale, String title, String description) {
        return new DataContentTranslatableField(
                new DataContentTranslation(locale, title, description, null));
    }
}
