package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.enums.AgeRating;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.port.repository.AgeRatingRepositoryPort;
import com.sitefilm.etl.domain.port.repository.FailedRecordRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Приводит сертификации TMDB к каноническому рейтингу через dictionary_external_mappings
 * (entity_type=5, ключ "<ISO>:<сертификация>"). Приоритет: US, затем страны производства,
 * затем любая доступная. Неизвестные ключи пишутся в failed-record, только если ни один кандидат не разрешился.
 */
@Component
public class TmdbAgeRatingResolver {

    private final AgeRatingRepositoryPort ageRatingRepository;
    private final FailedRecordRepositoryPort failedRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public TmdbAgeRatingResolver(AgeRatingRepositoryPort ageRatingRepository,
                                 FailedRecordRepositoryPort failedRecordsRepository,
                                 FailedRecordFactory failedRecordFactory) {
        this.ageRatingRepository = ageRatingRepository;
        this.failedRecordsRepository = failedRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    public AgeRating resolve(Long contentExternalId,
                             Map<String, String> certByCountry,
                             Set<String> productionCountries) {
        if (certByCountry.isEmpty()) {
            return null;
        }
        Set<String> priority = new LinkedHashSet<>();
        priority.add("US");
        priority.addAll(productionCountries);
        priority.addAll(certByCountry.keySet());
        List<String> unknownKeys = new ArrayList<>();
        for (String iso : priority) {
            String cert = certByCountry.get(iso);
            if (cert == null) continue;
            String key = iso + ":" + cert;
            Short canonicalId = ageRatingRepository.resolveId(Source.TMDB, key);
            if (canonicalId != null) {
                return AgeRating.getById(canonicalId);
            }
            unknownKeys.add(key);
        }
        for (String key : unknownKeys) {
            failedRecordsRepository.saveFailedRecord(
                    failedRecordFactory.getUnknownDictionaryKeyFailedRecord(
                            EntityType.CONTENT, contentExternalId, DictionaryType.AGE_RATING, key)
            );
        }
        return null;
    }
}
