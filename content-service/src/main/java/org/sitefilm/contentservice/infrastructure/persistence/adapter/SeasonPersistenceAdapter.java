package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.port.out.DeleteSeasonPort;
import org.sitefilm.contentservice.domain.port.out.LoadSeasonPort;
import org.sitefilm.contentservice.domain.port.out.SaveSeasonPort;
import org.sitefilm.contentservice.domain.season.Episode;
import org.sitefilm.contentservice.domain.season.Season;
import org.sitefilm.contentservice.domain.season.SeasonTranslation;
import org.sitefilm.contentservice.infrastructure.persistence.entity.EpisodeEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.EpisodeTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.SeasonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.SeasonTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.SeasonEntityMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.EpisodeJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.EpisodeTranslationJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.SeasonJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.SeasonTranslationJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional
public class SeasonPersistenceAdapter implements LoadSeasonPort, SaveSeasonPort, DeleteSeasonPort {

    private final SeasonJpaRepository seasonJpaRepository;
    private final SeasonTranslationJpaRepository seasonTranslationJpaRepository;
    private final EpisodeJpaRepository episodeJpaRepository;
    private final EpisodeTranslationJpaRepository episodeTranslationJpaRepository;
    private final SeasonEntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<Season> findById(Long id) {
        return seasonJpaRepository.findById(id).map(this::loadAggregate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Season> findByContentId(Long contentId) {
        return seasonJpaRepository.findByContentId(contentId).stream()
                .map(this::loadAggregate)
                .toList();
    }

    @Override
    public Season save(Season season) {
        SeasonEntity existing = season.getId() == null
                ? null
                : seasonJpaRepository.findById(season.getId()).orElse(null);
        SeasonEntity saved = seasonJpaRepository.save(mapper.toEntity(season, existing));
        Long seasonId = saved.getId();

        saveSeasonTranslations(seasonId, season.getTranslations());
        saveEpisodes(seasonId, season.getEpisodes());

        return loadAggregate(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (id == null || !seasonJpaRepository.existsById(id)) {
            return;
        }
        List<EpisodeEntity> episodes = episodeJpaRepository.findBySeasonId(id);
        episodes.forEach(e -> episodeTranslationJpaRepository.deleteByIdEpisodeId(e.getId()));
        episodeJpaRepository.deleteBySeasonId(id);
        seasonTranslationJpaRepository.deleteByIdSeasonId(id);
        seasonJpaRepository.deleteById(id);
    }

    private Season loadAggregate(SeasonEntity entity) {
        List<SeasonTranslationEntity> seasonTranslations =
                seasonTranslationJpaRepository.findByIdSeasonId(entity.getId());
        List<EpisodeEntity> episodes = episodeJpaRepository.findBySeasonId(entity.getId());
        List<Long> episodeIds = episodes.stream().map(EpisodeEntity::getId).toList();
        Map<Long, List<EpisodeTranslationEntity>> episodeTranslationsByEpisode =
                episodeTranslationJpaRepository.findByIdEpisodeIdIn(episodeIds).stream()
                        .collect(Collectors.groupingBy(t -> t.getId().getEpisodeId()));
        return mapper.toDomain(entity, seasonTranslations, episodes, episodeTranslationsByEpisode);
    }

    private void saveSeasonTranslations(Long seasonId, Set<SeasonTranslation> translations) {
        seasonTranslationJpaRepository.deleteByIdSeasonId(seasonId);
        if (translations == null || translations.isEmpty()) {
            return;
        }
        List<SeasonTranslationEntity> entities = translations.stream()
                .map(t -> mapper.toSeasonTranslationEntity(seasonId, t))
                .toList();
        seasonTranslationJpaRepository.saveAll(entities);
    }

    private void saveEpisodes(Long seasonId, Set<Episode> episodes) {
        List<EpisodeEntity> existingEpisodes = episodeJpaRepository.findBySeasonId(seasonId);
        existingEpisodes.forEach(e -> episodeTranslationJpaRepository.deleteByIdEpisodeId(e.getId()));
        episodeJpaRepository.deleteBySeasonId(seasonId);

        if (episodes == null || episodes.isEmpty()) {
            return;
        }
        List<EpisodeEntity> savedEpisodes = new ArrayList<>();
        for (Episode episode : episodes) {
            EpisodeEntity saved = episodeJpaRepository.save(
                    mapper.toEpisodeEntity(seasonId, episode, null));
            savedEpisodes.add(saved);
            Long episodeId = saved.getId();
            if (episode.getTranslations() != null && !episode.getTranslations().isEmpty()) {
                List<EpisodeTranslationEntity> translationEntities = episode.getTranslations().stream()
                        .map(t -> mapper.toEpisodeTranslationEntity(episodeId, t))
                        .toList();
                episodeTranslationJpaRepository.saveAll(translationEntities);
            }
        }
    }
}