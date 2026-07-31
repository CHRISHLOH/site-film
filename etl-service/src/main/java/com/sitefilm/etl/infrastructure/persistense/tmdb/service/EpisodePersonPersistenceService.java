package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.ref.EpisodePerson;
import com.sitefilm.etl.domain.port.repository.EpisodePersonRepositoryPort;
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

    public EpisodePersonPersistenceService(EpisodePersonRepositoryPort repository) {
        this.repository = repository;
    }

    @Transactional
    public void save(List<EpisodePerson> persons) {
        if (persons == null || persons.isEmpty()) return;
        try {
            repository.saveEpisodePersons(persons);
        } catch (DataIntegrityViolationException e) {
            log.warn("Batch insert for episode_persons failed; retrying one-by-one", e);
            persons.forEach(this::saveOneSafely);
        }
    }

    private void saveOneSafely(EpisodePerson p) {
        try {
            repository.saveOneEpisodePerson(p);
        } catch (DataAccessException ex) {
            log.error("Failed to save episode person: episodeId={}, personId={}, careerId={}, guest={}",
                    p.episodeId(), p.personId(), p.jobId(), p.guest(), ex);
        }
    }
}