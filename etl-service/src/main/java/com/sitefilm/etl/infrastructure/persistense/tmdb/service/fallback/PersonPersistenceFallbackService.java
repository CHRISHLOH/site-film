package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.port.repository.PersonRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.SavepointExecutor;
import com.sitefilm.etl.domain.model.person.PersonIds;
import com.sitefilm.etl.domain.model.person.PersonTranslationRow;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PersonPersistenceFallbackService {
    private final PersonRepositoryPort repository;
    private final FailedRecordRecorder recorder;
    private final FailedRecordFactory failedRecordFactory;
    private final SavepointExecutor savepoint;

    public PersonPersistenceFallbackService(PersonRepositoryPort repository, FailedRecordRecorder recorder, FailedRecordFactory failedRecordFactory, SavepointExecutor savepoint) {
        this.repository = repository;
        this.recorder = recorder;
        this.failedRecordFactory = failedRecordFactory;
        this.savepoint = savepoint;
    }

    public void saveOnePersonSafely(Person person, Map<Long, Person> personMap, List<Long> externalIds) {
        try {
            savepoint.run(() -> repository.saveOnePerson(person));
        } catch (DataAccessException e1) {
            personMap.remove(person.getExternalId());
            externalIds.remove(person.getExternalId());
            recorder.record(() -> failedRecordFactory.getSavePersonFailedRecord(person, e1));
        }
    }

    public void saveOnePersonTranslationSafely(PersonTranslationRow translationRow, List<PersonIds> personsWithId) {
        try {
            savepoint.run(() -> repository.saveOnePersonTranslation(translationRow));
        } catch (DataAccessException e1) {
            recorder.record(() -> failedRecordFactory.getSavePersonTranslationFailedRecord(translationRow, personsWithId, e1));
        }
    }
}
