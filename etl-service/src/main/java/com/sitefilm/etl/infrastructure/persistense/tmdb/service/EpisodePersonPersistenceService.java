package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.ref.EpisodePerson;
import com.sitefilm.etl.domain.port.repository.EpisodePersonRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class EpisodePersonPersistenceService {
    private final EpisodePersonRepositoryPort repository;
    private final FailedRecordsRepository failedRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public EpisodePersonPersistenceService(EpisodePersonRepositoryPort repository,
                                            FailedRecordsRepository failedRecordsRepository,
                                            FailedRecordFactory failedRecordFactory) {
        this.repository = repository;
        this.failedRecordsRepository = failedRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Transactional
    public void save(List<EpisodePerson> persons) {
        if (persons == null || persons.isEmpty()) return;
        try {
            repository.saveEpisodePersons(persons);
        } catch (DataIntegrityViolationException e) {
            log.warn("Пакетная вставка episode_persons не удалась, пробуем по одной", e);
            persons.forEach(this::saveOneSafely);
        }
    }

    private void saveOneSafely(EpisodePerson p) {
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