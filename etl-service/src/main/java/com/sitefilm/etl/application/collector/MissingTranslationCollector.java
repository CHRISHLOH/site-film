package com.sitefilm.etl.application.collector;

import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.translations.TranslationContentType;
import com.sitefilm.etl.domain.model.translations.TranslationProcess;
import com.sitefilm.etl.domain.model.translations.TranslationStatus;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class MissingTranslationCollector {
    private static final List<String> LOCALES = LocaleRegistry.getSortedLocales();
    private static final TranslationStatus RAW_STATUS = TranslationStatus.RAW;
    private static final TranslationStatus NULL_STATUS = TranslationStatus.NULL;
    private final LocaleRegistry localeRegistry;

    public MissingTranslationCollector(LocaleRegistry localeRegistry) {
        this.localeRegistry = localeRegistry;
    }

    public List<TranslationProcess> collectMissingTranslations(List<? extends TranslatableFieldProvider> contentTranslations, Long entityId, TranslationContentType contentType) {
        List<TranslationProcess> result = new ArrayList<>();
        Map<String, TranslatableFieldProvider> translationsByLocale = contentTranslations.stream().collect(Collectors.toMap(TranslatableFieldProvider::locale, t -> t));
        Map<String, OriginalTranslationInfo> originalInfo = findOriginal(translationsByLocale);
        LOCALES.forEach(locale -> {
            TranslatableFieldProvider translatableFieldProvider = translationsByLocale.get(locale);
            if (translatableFieldProvider != null) {
                translatableFieldProvider.fields().forEach((field, value) -> {
                    String origValue = Optional.ofNullable(originalInfo.get(field))
                            .map(OriginalTranslationInfo::value)
                            .orElse(null);
                    if (value == null && origValue != null) {
                        result.add(new TranslationProcess(
                                null,
                                entityId,
                                contentType,
                                field,
                                originalInfo.get(field).value(),
                                null,
                                localeRegistry.dbLocaleTo639(originalInfo.get(field).locale()),
                                localeRegistry.dbLocaleTo639(locale),
                                RAW_STATUS));
                    } if (value == null && origValue == null) {
                        result.add(new TranslationProcess(
                                null,
                                entityId,
                                contentType,
                                field,
                                null,
                                null,
                                localeRegistry.dbLocaleTo639(DBIso.ISO_EN.getCode()),
                                localeRegistry.dbLocaleTo639(locale),
                                NULL_STATUS
                        ));
                    }
                });
            }
        });
        return result;
    }

    private Map<String, OriginalTranslationInfo> findOriginal(Map<String, TranslatableFieldProvider> translationsByLocale) {
        TranslatableFieldProvider tfp = translationsByLocale.get(DBIso.ISO_EN.getCode());
        Map<String, OriginalTranslationInfo> result = new HashMap<>();
        if (tfp != null) {
            tfp.fields().forEach((field, value) -> {
                if (value != null) {
                    result.put(field, new OriginalTranslationInfo(value, DBIso.ISO_EN.getCode()));
                } else {
                    result.put(field, null);
                }
            });
        }
        result.forEach((field, value) -> {
            if (value == null) {
                for (String locale : LOCALES) {
                    TranslatableFieldProvider otherTfp = translationsByLocale.get(locale);
                    if (otherTfp != null) {
                        String otherValue = otherTfp.fields().get(field);
                        if (otherValue != null) {
                            result.put(field, new OriginalTranslationInfo(otherValue, locale));
                            break;
                        }
                    }
                }
            }
        });
        return result;
    }
}
