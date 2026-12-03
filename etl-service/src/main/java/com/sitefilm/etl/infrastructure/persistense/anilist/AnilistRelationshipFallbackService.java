package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.ref.ContentCharacter;
import com.sitefilm.etl.domain.model.ref.ContentStudio;
import com.sitefilm.etl.domain.model.ref.ContentTag;
import com.sitefilm.etl.domain.port.repository.ContentCharacterRepositoryPort;
import com.sitefilm.etl.domain.port.repository.ContentStudioRepositoryPort;
import com.sitefilm.etl.domain.port.repository.ContentTagRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class AnilistRelationshipFallbackService {
    private final ContentCharacterRepositoryPort characterRepository;
    private final ContentStudioRepositoryPort studioRepository;
    private final ContentTagRepositoryPort tagRepository;
    private final FailedRecordsRepository failedRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public AnilistRelationshipFallbackService(ContentCharacterRepositoryPort characterRepository,
                                               ContentStudioRepositoryPort studioRepository,
                                               ContentTagRepositoryPort tagRepository,
                                               FailedRecordsRepository failedRecordsRepository,
                                               FailedRecordFactory failedRecordFactory) {
        this.characterRepository = characterRepository;
        this.studioRepository = studioRepository;
        this.tagRepository = tagRepository;
        this.failedRecordsRepository = failedRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Transactional(propagation = Propagation.NESTED)
    public void saveOneContentCharacterSafely(ContentCharacter contentCharacter) {
        try {
            characterRepository.saveOneContentCharacter(contentCharacter);
        } catch (DataAccessException e) {
            try {
                failedRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getContentCharacterFailedRecord(contentCharacter, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для content_character contentId={}", contentCharacter.contentId(), ex);
            }
        }
    }

    @Transactional(propagation = Propagation.NESTED)
    public void saveOneContentStudioSafely(ContentStudio contentStudio) {
        try {
            studioRepository.saveOneContentStudio(contentStudio);
        } catch (DataAccessException e) {
            try {
                failedRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getContentStudioFailedRecord(contentStudio, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для content_studio contentId={}", contentStudio.contentId(), ex);
            }
        }
    }

    @Transactional(propagation = Propagation.NESTED)
    public void saveOneContentTagSafely(ContentTag contentTag) {
        try {
            tagRepository.saveOneContentTag(contentTag);
        } catch (DataAccessException e) {
            try {
                failedRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getContentTagFailedRecord(contentTag, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для content_tag contentId={}", contentTag.contentId(), ex);
            }
        }
    }
}
