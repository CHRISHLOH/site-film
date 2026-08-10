package com.sitefilm.etl.application.aggregator;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.content.Episode;
import com.sitefilm.etl.domain.model.content.EpisodeCredit;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.enums.ContentRoleType;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.domain.model.provider.ProviderRole;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class RoleCollector {
    private final DictionaryRegistry dictionaryRegistry;

    public RoleCollector(DictionaryRegistry dictionaryRegistry) {
        this.dictionaryRegistry = dictionaryRegistry;
    }

    public Map<Long, List<ProviderRole>> collectRoles(ProviderCredits credits) {
        Map<Long, Map<Short, ProviderRole>> dedupByPersonAndCareer = new HashMap<>();
        for (ProviderCast cast : credits.cast()) {
            if (cast == null || cast.externalId() == null) continue;
            Career career = new Career(null, CareerType.ACTORS, Map.of(DBIso.ISO_EN.getCode(), "Actor"));
            Short careerId = dictionaryRegistry.getCareer(career).getId();
            dedupByPersonAndCareer
                    .computeIfAbsent(cast.externalId(), k -> new HashMap<>())
                    .putIfAbsent(careerId, new ProviderRole(cast.externalId(),
                            ContentRoleType.CAST,
                            cast.order(),
                            cast.character(),
                            careerId,
                            false
                    ));
        }
        for (ProviderCrew crew : credits.crew()) {
            if (crew == null || crew.externalId() == null || crew.department() == null || crew.job() == null) {
                continue;
            }
            Career career = new Career(null, CareerType.fromTmdb(crew.department()), Map.of(DBIso.ISO_EN.getCode(), crew.job()));
            Short careerId = dictionaryRegistry.getCareer(career).getId();
            dedupByPersonAndCareer
                    .computeIfAbsent(crew.externalId(), k -> new HashMap<>())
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
                        ProviderRole role = toProviderRole(credit);
                        if (role == null) continue;
                        dedupByPersonAndCareer
                                .computeIfAbsent(credit.externalId(), k -> new HashMap<>())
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

    private ProviderRole toProviderRole(EpisodeCredit credit) {
        if (credit.externalId() == null) return null;
        if (credit.guest()) {
            Career career = new Career(null, CareerType.ACTORS, Map.of(DBIso.ISO_EN.getCode(), "Actor"));
            return new ProviderRole(
                    credit.externalId(),
                    ContentRoleType.CAST,
                    credit.order(),
                    credit.character(),
                    dictionaryRegistry.getCareer(career).getId(),
                    true
            );
        } else {
            if (credit.department() == null || credit.job() == null) return null;
            Career career = new Career(null, CareerType.fromTmdb(credit.department()), Map.of(DBIso.ISO_EN.getCode(), credit.job()));
            return new ProviderRole(
                    credit.externalId(),
                    ContentRoleType.CREW,
                    null,
                    null,
                    dictionaryRegistry.getCareer(career).getId(),
                    false
            );
        }
    }

    public List<Long> episodePersonExternalIds(Map<Long, Map<Long, List<ProviderRole>>> episodeRoles) {
        if (episodeRoles == null) return List.of();
        return episodeRoles.values().stream()
                .flatMap(personMap -> personMap.keySet().stream())
                .distinct()
                .toList();
    }
}
