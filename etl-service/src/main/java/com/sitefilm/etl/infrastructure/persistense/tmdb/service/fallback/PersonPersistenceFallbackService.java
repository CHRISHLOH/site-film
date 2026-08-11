package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.port.repository.PersonRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.domain.model.person.PersonIds;
import com.sitefilm.etl.domain.model.person.PersonTranslationRow;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class PersonPersistenceFallbackService {
    private final PersonRepositoryPort repository;
    private final FailedRecordsRepository failedRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public PersonPersistenceFallbackService(PersonRepositoryPort repository, FailedRecordsRepository failedRecordsRepository, FailedRecordFactory failedRecordFactory) {
        this.repository = repository;
        this.failedRecordsRepository = failedRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Transactional(propagation = Propagation.NESTED)
    public void saveOnePersonSafely(Person person, Map<Long, Person> personMap, List<Long> externalIds) {
        try{
            repository.saveOnePerson(person);
        } catch (DataAccessException e1) {
            personMap.remove(person.getExternalId());
            externalIds.remove(person.getExternalId());
            try {
                failedRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getSavePersonFailedRecord(person, e1)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для персоны externalId={}", person.getExternalId(), ex);
            }
        }
    }

    @Transactional(propagation = Propagation.NESTED)
    public void saveOnePersonTranslationSafely(PersonTranslationRow translationRow, List<PersonIds> personsWithId) {
        try {
            repository.saveOnePersonTranslation(translationRow);
        } catch (DataAccessException e1){
            try {
                failedRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getSavePersonTranslationFailedRecord(translationRow, personsWithId, e1)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для перевода персоны personId={}", translationRow.personId(), ex);
            }
        }
    }
}
