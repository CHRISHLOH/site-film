package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.application.mapper.anilist.AnilistMappedPersons;
import com.sitefilm.etl.application.mapper.anilist.AnilistMappedContent;
import com.sitefilm.etl.application.mapper.anilist.AnilistPersonRole;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.ref.ContentGenre;
import com.sitefilm.etl.domain.model.ref.ContentPerson;
import com.sitefilm.etl.domain.model.ref.ContentRelation;
import com.sitefilm.etl.domain.model.ref.EpisodeInsertRow;
import com.sitefilm.etl.domain.port.repository.AnimeDetailsRepositoryPort;
import com.sitefilm.etl.domain.port.repository.ContentRelationsRepositoryPort;
import com.sitefilm.etl.domain.port.repository.ContentTagRepositoryPort;
import com.sitefilm.etl.domain.port.repository.RelationshipsRepositoryPort;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.ContentPersistenceService;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.PersonPersistenceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

@Service
public class AniListPersistenceService {

    private final ContentPersistenceService contentPersistenceService;
    private final AnimeDetailsRepositoryPort animeDetailsRepository;
    private final ContentTagRepositoryPort contentTagRepository;
    private final RelationshipsRepositoryPort relationshipsRepository;
    private final PersonPersistenceService personPersistenceService;
    private final ContentRelationsRepositoryPort contentRelationsRepository;
    private final SeriesDetailsRepositoryPort seriesDetailsRepository;

    public AniListPersistenceService(ContentPersistenceService contentPersistenceService,
                                     AnimeDetailsRepositoryPort animeDetailsRepository,
                                     ContentTagRepositoryPort contentTagRepository,
                                     RelationshipsRepositoryPort relationshipsRepository,
                                     PersonPersistenceService personPersistenceService,
                                     ContentRelationsRepositoryPort contentRelationsRepository,
                                     SeriesDetailsRepositoryPort seriesDetailsRepository) {
        this.contentPersistenceService = contentPersistenceService;
        this.animeDetailsRepository = animeDetailsRepository;
        this.contentTagRepository = contentTagRepository;
        this.relationshipsRepository = relationshipsRepository;
        this.personPersistenceService = personPersistenceService;
        this.contentRelationsRepository = contentRelationsRepository;
        this.seriesDetailsRepository = seriesDetailsRepository;
    }

    @Transactional
    public Long saveContent(AnilistMappedContent mapped) {
        Long contentId = contentPersistenceService.save(mapped.content());
        animeDetailsRepository.saveAnimeDetails(mapped.animeDetails(), contentId);
        contentTagRepository.saveTags(mapped.tags(), contentId);

        Set<ContentGenre> genres = mapped.content().getGenres();
        List<ContentGenre> contentGenres = genres == null
                ? List.of()
                : genres.stream()
                .map(genre -> new ContentGenre(contentId, genre.genreId(), genre.displayOrder()))
                .toList();
        relationshipsRepository.saveGenres(contentGenres);
        return contentId;
    }

    @Transactional
    public void savePersons(AnilistMappedPersons mapped, Long contentId) {
        Set<Person> saved = personPersistenceService.save(mapped.persons());
        Map<Long, Long> personIdsByExternalId = new HashMap<>();
        if (saved != null) {
            for (Person person : saved) {
                if (person.getExternalId() != null && person.getId() != null) {
                    personIdsByExternalId.put(person.getExternalId(), person.getId());
                }
            }
        }

        List<AnilistPersonRole> roles = mapped.roles() == null ? List.of() : mapped.roles();
        List<ContentPerson> contentPersons = new ArrayList<>();
        for (AnilistPersonRole role : roles) {
            Long personId = personIdsByExternalId.get(role.personExternalId());
            if (personId == null) {
                continue;
            }
            contentPersons.add(new ContentPerson(
                    contentId,
                    personId,
                    role.careerId(),
                    role.characterName(),
                    role.order(),
                    role.languageId()
            ));
        }
        relationshipsRepository.saveContentPerson(contentPersons);
    }

    public void saveRelations(List<ContentRelation> relations) {
        contentRelationsRepository.saveRelations(relations);
    }

    @Transactional
    public void saveSyntheticSeasonAndEpisodes(Long contentId,
                                               Integer episodeCount,
                                               Integer runtime,
                                               LocalDate firstAirDate) {
        if (episodeCount == null || episodeCount <= 0) {
            return;
        }
        Season season = new Season(1, episodeCount, firstAirDate, null, null, null, List.of(), List.of());
        seriesDetailsRepository.insertSeasons(List.of(season), contentId);

        Long seasonId = seriesDetailsRepository.findSeasonIds(contentId).get((short) 1);
        if (seasonId == null) {
            return;
        }

        List<EpisodeInsertRow> rows = IntStream.rangeClosed(1, episodeCount)
                .mapToObj(i -> new EpisodeInsertRow(seasonId, i, runtime, null, null, null))
                .toList();
        seriesDetailsRepository.insertEpisodes(rows);
    }
}
