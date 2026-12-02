package com.sitefilm.etl.application.aggregator;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.content.Episode;
import com.sitefilm.etl.domain.model.content.EpisodeCredit;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.enums.ContentRoleType;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.domain.model.provider.ProviderRole;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class RoleCollector {
    private final DictionaryRegistry dictionaryRegistry;
    private final FailedRecordsRepository failedRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;
    private static final Career ACTORS_CAREER =
            new Career(null, CareerType.ACTORS, Map.of(DBIso.ISO_EN.getCode(), "Actor"));

    public RoleCollector(DictionaryRegistry dictionaryRegistry,
                         FailedRecordsRepository failedRecordsRepository,
                         FailedRecordFactory failedRecordFactory) {
        this.dictionaryRegistry = dictionaryRegistry;
        this.failedRecordsRepository = failedRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    public Map<Long, List<ProviderRole>> collectRoles(ProviderCredits credits) {
        Map<Long, Map<Short, ProviderRole>> dedupByPersonAndCareer = new HashMap<>();
        Short actorsCareerId = null;
        for (ProviderCast cast : credits.cast()) {
            if (cast == null || cast.externalId() == null) continue;
            if (actorsCareerId == null) {
                actorsCareerId = requireActorsCareerId();
            }
            dedupByPersonAndCareer
                    .computeIfAbsent(cast.externalId(), _ -> new HashMap<>())
                    .putIfAbsent(actorsCareerId, new ProviderRole(cast.externalId(),
                            ContentRoleType.CAST,
                            cast.order(),
                            cast.character(),
                            actorsCareerId,
                            false
                    ));
        }
        for (ProviderCrew crew : credits.crew()) {
            if (crew == null || crew.externalId() == null || crew.department() == null || crew.job() == null) {
                continue;
            }
            Career career = new Career(null, CareerType.fromTmdb(crew.department()), Map.of(DBIso.ISO_EN.getCode(), crew.job()));
            Career canonical = dictionaryRegistry.getCareer(career);
            if (canonical == null) {
                saveUnknownCareer(EntityType.RELATIONSHIP, crew.externalId(), crew.job());
                continue;
            }
            Short careerId = canonical.getId();
            dedupByPersonAndCareer
                    .computeIfAbsent(crew.externalId(), _ -> new HashMap<>())
                    .putIfAbsent(careerId, new ProviderRole(crew.externalId(),
                            ContentRoleType.CREW,
                            null,
                            null,
                            careerId,
                            false
                    ));
        }
        Map<Long, List<ProviderRole>> rolesByPersonId = new HashMap<>();
        dedupByPersonAndCareer.forEach((personId, careerMap) ->
                rolesByPersonId.put(personId, new ArrayList<>(careerMap.values())));
        return rolesByPersonId;
    }

    public Map<Long, Map<Long, List<ProviderRole>>> collectEpisodeRoles(SeriesDetails seriesDetails) {
        Map<Long, Map<Long, List<ProviderRole>>> result = new HashMap<>();
        if (seriesDetails == null || seriesDetails.seasons() == null) {
            return result;
        }
        for (Season season : seriesDetails.seasons()) {
            if (season.episodes() == null) continue;
            for (Episode episode : season.episodes()) {
                if (episode.externalId() == null) continue;
                Map<Long, Map<Short, ProviderRole>> dedupByPersonAndCareer = new HashMap<>();
                if (episode.credits() != null) {
                    for (EpisodeCredit credit : episode.credits()) {
                        ProviderRole role = toProviderRole(credit, episode.externalId());
                        if (role == null) continue;
                        dedupByPersonAndCareer
                                .computeIfAbsent(credit.externalId(), _ -> new HashMap<>())
                                .putIfAbsent(role.careerId(), role);
                    }
                }
                Map<Long, List<ProviderRole>> rolesByPerson = new HashMap<>();
                dedupByPersonAndCareer.forEach((personId, careerMap) ->
                        rolesByPerson.put(personId, new ArrayList<>(careerMap.values())));
                result.put(episode.externalId(), rolesByPerson);
            }
        }
        return result;
    }

    private ProviderRole toProviderRole(EpisodeCredit credit, Long episodeExternalId) {
        if (credit.externalId() == null) return null;
        if (credit.guest()) {
            return new ProviderRole(
                    credit.externalId(),
                    ContentRoleType.CAST,
                    credit.order(),
                    credit.character(),
                    requireActorsCareerId(),
                    true
            );
        } else {
            if (credit.department() == null || credit.job() == null) return null;
            Career career = new Career(null, CareerType.fromTmdb(credit.department()), Map.of(DBIso.ISO_EN.getCode(), credit.job()));
            Career canonical = dictionaryRegistry.getCareer(career);
            if (canonical == null) {
                saveUnknownCareer(EntityType.EPISODE_PERSON, episodeExternalId, credit.job());
                return null;
            }
            return new ProviderRole(
                    credit.externalId(),
                    ContentRoleType.CREW,
                    null,
                    null,
                    canonical.getId(),
                    false
            );
        }
    }

    private Short requireActorsCareerId() {
        Career actors = dictionaryRegistry.getCareer(ACTORS_CAREER);
        if (actors == null) {
            throw new IllegalStateException("Каноническая должность Actor (Actors) не найдена в справочнике careers");
        }
        return actors.getId();
    }

    private void saveUnknownCareer(EntityType entityType, Long externalId, String job) {
        failedRecordsRepository.saveFailedRecord(
                failedRecordFactory.getUnknownDictionaryKeyFailedRecord(entityType, externalId, DictionaryType.CAREER, job)
        );
    }

    public List<Long> episodePersonExternalIds(Map<Long, Map<Long, List<ProviderRole>>> episodeRoles) {
        if (episodeRoles == null) return List.of();
        return episodeRoles.values().stream()
                .flatMap(personMap -> personMap.keySet().stream())
                .distinct()
                .toList();
    }
}
