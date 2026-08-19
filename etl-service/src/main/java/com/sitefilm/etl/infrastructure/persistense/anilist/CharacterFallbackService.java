package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.character.Character;
import com.sitefilm.etl.domain.port.repository.CharacterRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class CharacterFallbackService {
    private final CharacterRepositoryPort repository;
    private final FailedRecordsRepository failedRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public CharacterFallbackService(CharacterRepositoryPort repository,
                                     FailedRecordsRepository failedRecordsRepository,
                                     FailedRecordFactory failedRecordFactory) {
        this.repository = repository;
        this.failedRecordsRepository = failedRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Transactional(propagation = Propagation.NESTED)
    public void saveOneCharacterSafely(Character character) {
        try {
            repository.saveOneCharacter(character);
        } catch (DataAccessException e) {
            try {
                failedRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getSaveCharacterFailedRecord(character, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для персонажа externalId={}", character.getExternalId(), ex);
            }
        }
    }
}
