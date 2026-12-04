package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.model.ref.ContentCountry;
import com.sitefilm.etl.domain.model.ref.ContentGenre;
import com.sitefilm.etl.domain.model.ref.ContentLanguage;
import com.sitefilm.etl.domain.model.ref.ContentPerson;
import com.sitefilm.etl.domain.port.repository.RelationshipsRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.SavepointExecutor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Service
public class RelationshipFallbackService {
    private final RelationshipsRepositoryPort repository;
    private final FailedRecordFactory failedRecordFactory;
    private final FailedRecordsRepository failedRecordsRepository;
    private final SavepointExecutor savepoint;

    public RelationshipFallbackService(RelationshipsRepositoryPort repository, FailedRecordFactory failedRecordFactory, FailedRecordsRepository failedRecordsRepository, SavepointExecutor savepoint) {
        this.repository = repository;
        this.failedRecordFactory = failedRecordFactory;
        this.failedRecordsRepository = failedRecordsRepository;
        this.savepoint = savepoint;
    }

    public void saveOneCountrySafely(ContentCountry contentCountry) {
        try {
            savepoint.run(() -> repository.saveOneCountry(contentCountry));
        } catch (DataAccessException ex) {
            FailedRecord fr = failedRecordFactory.getContentCountryFailedRecord(contentCountry, ex);
            failedRecordsRepository.saveFailedRecord(fr);
        }
    }

    public void saveOneGenreSafely(ContentGenre contentGenre) {
        try {
            savepoint.run(() -> repository.saveOneGenre(contentGenre));
        } catch (DataAccessException ex) {
            FailedRecord fr = failedRecordFactory.getContentGenreFailedRecord(contentGenre, ex);
            failedRecordsRepository.saveFailedRecord(fr);
        }
    }

    public void saveOneLanguageSafely(ContentLanguage contentLanguage) {
        try {
            savepoint.run(() -> repository.saveOneLanguage(contentLanguage));
        } catch (DataAccessException ex) {
            FailedRecord fr = failedRecordFactory.getContentLanguageFailedRecord(contentLanguage, ex);
            failedRecordsRepository.saveFailedRecord(fr);
        }
    }

    public void saveOneContentPersonSafely(ContentPerson contentPerson) {
        try {
            savepoint.run(() -> repository.saveOneContentPerson(contentPerson));
        } catch (DataAccessException ex) {
            FailedRecord fr = failedRecordFactory.getContentPersonFailedRecord(contentPerson, ex);
            failedRecordsRepository.saveFailedRecord(fr);
        }
    }
}
