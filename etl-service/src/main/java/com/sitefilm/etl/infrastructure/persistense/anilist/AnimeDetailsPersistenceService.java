package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.content.AnimeDetails;
import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.ContentDetailsPersistenceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AnimeDetailsPersistenceService implements ContentDetailsPersistenceService {
    private final AnimeDetailsFallbackService fallbackService;
    private final FailedRecordsRepository failureRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public AnimeDetailsPersistenceService(AnimeDetailsFallbackService fallbackService,
                                          FailedRecordsRepository failureRecordsRepository,
                                          FailedRecordFactory failedRecordFactory) {
        this.fallbackService = fallbackService;
        this.failureRecordsRepository = failureRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Override
    public ContentType supports() {
        return ContentType.ANIME;
    }

    @Override
    public void saveDetails(Details details, Long contentId, Long externalId) {
        AnimeDetails animeDetails = (AnimeDetails) details;
        try {
            fallbackService.persistAnimeDetails(animeDetails, contentId);
        } catch (DataIntegrityViolationException e) {
            log.error("Ошибка сохранения деталей аниме контента {} (externalId={})", contentId, externalId, e);
            try {
                failureRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getSaveAnimeDetailsFailedRecord(animeDetails, externalId, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для аниме externalId={}", externalId, ex);
            }
        } catch (DataAccessException e) {
            log.error("Неожиданная ошибка БД при сохранении деталей аниме контента {} (externalId={})", contentId, externalId, e);
            try {
                failureRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getSaveAnimeDetailsFailedRecord(animeDetails, externalId, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для аниме externalId={}", externalId, ex);
            }
            throw e;
        }
    }
}
