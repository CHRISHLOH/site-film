package com.sitefilm.etl.application.strategies.tmdb;

import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
import com.sitefilm.etl.application.strategies.context.SeriesExtras;
import com.sitefilm.etl.domain.model.person.PersonRef;
import com.sitefilm.etl.domain.model.provider.ProviderRole;
import com.sitefilm.etl.domain.model.ref.EpisodePerson;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.EpisodePersonPersistenceService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PersistEpisodeRelationships implements LoadStep {
    private final EpisodePersonPersistenceService episodePersonService;
    private final SeriesDetailsRepositoryPort seriesDetailsRepository;

    public PersistEpisodeRelationships(EpisodePersonPersistenceService episodePersonService,
                                       SeriesDetailsRepositoryPort seriesDetailsRepository) {
        this.episodePersonService = episodePersonService;
        this.seriesDetailsRepository = seriesDetailsRepository;
    }

    @Override
    public ContentLoadContext execute(ContentLoadContext context) {
        SeriesExtras seriesExtras = context.seriesExtras();
        if (seriesExtras == null) {
            return context;
        }
        Map<Long, Map<Long, List<ProviderRole>>> episodeRoles = seriesExtras.episodeRoles();
        if (episodeRoles.isEmpty()) {
            return context;
        }
        Set<PersonRef> savedPersons = context.savedPersons();
        Long contentId = context.savedContentId();
        if (savedPersons == null || contentId == null) {
            return context;
        }
        Map<Long, Long> episodeDbIdByRef = seriesDetailsRepository.findEpisodeIdsByExternalId(contentId);
        if (episodeDbIdByRef.isEmpty()) {
            return context;
        }
        Map<Long, PersonRef> personByExternalId = savedPersons.stream()
                .collect(Collectors.toMap(PersonRef::externalId, Function.identity(), (a, _) -> a));
        List<EpisodePerson> rows = new ArrayList<>();
        episodeRoles.forEach((episodeExternalId, personRoles) -> {
            Long dbEpisodeId = episodeDbIdByRef.get(episodeExternalId);
            if (dbEpisodeId == null) return;
            personRoles.forEach((personExternalId, roles) -> {
                PersonRef person = personByExternalId.get(personExternalId);
                if (person == null || person.id() == null) return;
                for (ProviderRole role : roles) {
                    rows.add(new EpisodePerson(
                            dbEpisodeId,
                            person.id(),
                            role.careerId(),
                            role.character(),
                            role.order(),
                            role.guest()
                    ));
                }
            });
        });
        episodePersonService.save(rows);
        return context;
    }
}
