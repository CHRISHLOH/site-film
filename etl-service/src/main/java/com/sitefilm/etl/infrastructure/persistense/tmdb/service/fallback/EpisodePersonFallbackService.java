package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.ref.EpisodePerson;
import com.sitefilm.etl.domain.port.repository.EpisodePersonRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class EpisodePersonFallbackService {
    private final EpisodePersonRepositoryPort repository;
    private final FailedRecordsRepository failedRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public EpisodePersonFallbackService(EpisodePersonRepositoryPort repository,
                                        FailedRecordsRepository failedRecordsRepository,
                                        FailedRecordFactory failedRecordFactory) {
        this.repository = repository;
        this.failedRecordsRepository = failedRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Transactional(propagation = Propagation.NESTED)
    public void saveOneEpisodePersonSafely(EpisodePerson p) {
        try {
            repository.saveOneEpisodePerson(p);
        } catch (DataAccessException ex) {
            log.error("Ошибка сохранения episode_person: episodeId={}, personId={}, careerId={}, guest={}",
                    p.episodeId(), p.personId(), p.jobId(), p.guest(), ex);
            failedRecordsRepository.saveFailedRecord(
                    failedRecordFactory.getEpisodePersonFailedRecord(p, ex)
            );
        }
    }
}