package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.ref.EpisodePerson;
import com.sitefilm.etl.domain.port.repository.EpisodePersonRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.SavepointExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EpisodePersonFallbackService {
    private final EpisodePersonRepositoryPort repository;
    private final FailedRecordRecorder recorder;
    private final FailedRecordFactory failedRecordFactory;
    private final SavepointExecutor savepoint;

    public EpisodePersonFallbackService(EpisodePersonRepositoryPort repository,
                                        FailedRecordRecorder recorder,
                                        FailedRecordFactory failedRecordFactory,
                                        SavepointExecutor savepoint) {
        this.repository = repository;
        this.recorder = recorder;
        this.failedRecordFactory = failedRecordFactory;
        this.savepoint = savepoint;
    }

    public void saveOneEpisodePersonSafely(EpisodePerson p) {
        try {
            savepoint.run(() -> repository.saveOneEpisodePerson(p));
        } catch (DataAccessException ex) {
            log.error("Ошибка сохранения episode_person: episodeId={}, personId={}, careerId={}, guest={}",
                    p.episodeId(), p.personId(), p.jobId(), p.guest(), ex);
            recorder.record(() -> failedRecordFactory.getEpisodePersonFailedRecord(p, ex));
        }
    }
}
