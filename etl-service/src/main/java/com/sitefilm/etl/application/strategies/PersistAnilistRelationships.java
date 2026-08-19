package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;
import com.sitefilm.etl.domain.model.character.CharacterRef;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.person.PersonRef;
import com.sitefilm.etl.domain.model.provider.ProviderCharacterEdge;
import com.sitefilm.etl.domain.model.provider.ProviderStaffEdge;
import com.sitefilm.etl.domain.model.provider.ProviderStudio;
import com.sitefilm.etl.domain.model.provider.ProviderTag;
import com.sitefilm.etl.domain.model.ref.ContentCharacter;
import com.sitefilm.etl.domain.model.ref.ContentGenre;
import com.sitefilm.etl.domain.model.ref.ContentPerson;
import com.sitefilm.etl.domain.model.ref.ContentStudio;
import com.sitefilm.etl.domain.model.ref.ContentTag;
import com.sitefilm.etl.domain.model.ref.RelationshipsAggregatedData;
import com.sitefilm.etl.infrastructure.persistense.anilist.AnilistRelationshipsRepositoryService;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.RelationshipsRepositoryService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PersistAnilistRelationships implements AnilistLoadStep {

    private final RelationshipsRepositoryService relationshipsRepositoryService;
    private final AnilistRelationshipsRepositoryService anilistRelationshipsService;

    public PersistAnilistRelationships(RelationshipsRepositoryService relationshipsRepositoryService,
                                       AnilistRelationshipsRepositoryService anilistRelationshipsService) {
        this.relationshipsRepositoryService = relationshipsRepositoryService;
        this.anilistRelationshipsService = anilistRelationshipsService;
    }

    @Override
    public AnilistLoadContext execute(AnilistLoadContext context) {
        Long contentId = context.savedContentId();
        if (contentId == null) {
            return context;
        }
        saveGenresCountriesLanguages(context, contentId);
        saveContentCharacters(context, contentId);
        saveContentStudios(context, contentId);
        saveContentTags(context, contentId);
        saveContentPersons(context, contentId);
        return context;
    }

    private void saveGenresCountriesLanguages(AnilistLoadContext context, Long contentId) {
        if (context.connectionsOnly()) return;
        Content content = context.content();
        if (content == null) return;
        List<ContentGenre> contentGenres = content.getGenres() == null
                ? Collections.emptyList()
                : content.getGenres().stream()
                        .map(cg -> new ContentGenre(contentId, cg.genreId(), cg.displayOrder()))
                        .toList();
        RelationshipsAggregatedData data = new RelationshipsAggregatedData(
                content.getCountries() == null
                        ? Collections.emptyList()
                        : content.getCountries().stream().map(c -> new com.sitefilm.etl.domain.model.ref.ContentCountry(contentId, c)).toList(),
                contentGenres,
                content.getSpokenLanguages() == null
                        ? Collections.emptyList()
                        : content.getSpokenLanguages().stream().map(l -> new com.sitefilm.etl.domain.model.ref.ContentLanguage(contentId, l)).toList(),
                Collections.emptyList()
        );
        relationshipsRepositoryService.save(data);
    }

    private void saveContentCharacters(AnilistLoadContext context, Long contentId) {
        List<ProviderCharacterEdge> edges = context.characterEdges();
        Set<CharacterRef> savedCharacters = context.savedCharacters();
        if (edges == null || edges.isEmpty() || savedCharacters == null) return;
        Map<Long, CharacterRef> byExternal = savedCharacters.stream()
                .collect(Collectors.toMap(CharacterRef::externalId, Function.identity(), (a, b) -> a));
        List<ContentCharacter> contentCharacters = new ArrayList<>();
        for (ProviderCharacterEdge edge : edges) {
            if (edge.character() == null || edge.character().externalId() == null) continue;
            CharacterRef ref = byExternal.get(edge.character().externalId());
            if (ref == null || ref.id() == null) continue;
            contentCharacters.add(new ContentCharacter(contentId, ref.id(), edge.role()));
        }
        if (!contentCharacters.isEmpty()) {
            anilistRelationshipsService.saveContentCharacters(contentCharacters);
        }
    }

    private void saveContentStudios(AnilistLoadContext context, Long contentId) {
        List<ProviderStudio> studios = context.studios();
        if (studios == null || studios.isEmpty()) return;
        Set<com.sitefilm.etl.domain.model.studio.Studio> savedStudios = context.savedStudios();
        if (savedStudios == null) return;
        Map<Long, com.sitefilm.etl.domain.model.studio.Studio> byExternal = savedStudios.stream()
                .collect(Collectors.toMap(com.sitefilm.etl.domain.model.studio.Studio::getExternalId,
                        Function.identity(), (a, b) -> a));
        List<ContentStudio> contentStudios = new ArrayList<>();
        for (ProviderStudio ps : studios) {
            if (ps.externalId() == null) continue;
            com.sitefilm.etl.domain.model.studio.Studio studio = byExternal.get(ps.externalId());
            if (studio == null || studio.getId() == null) continue;
            contentStudios.add(new ContentStudio(contentId, studio.getId(), ps.isMain()));
        }
        if (!contentStudios.isEmpty()) {
            anilistRelationshipsService.saveContentStudios(contentStudios);
        }
    }

    private void saveContentTags(AnilistLoadContext context, Long contentId) {
        List<ProviderTag> tags = context.tags();
        if (tags == null || tags.isEmpty()) return;
        Set<com.sitefilm.etl.domain.model.tag.Tag> savedTags = context.savedTags();
        if (savedTags == null) return;
        Map<Long, com.sitefilm.etl.domain.model.tag.Tag> byExternal = savedTags.stream()
                .collect(Collectors.toMap(com.sitefilm.etl.domain.model.tag.Tag::getExternalId,
                        Function.identity(), (a, b) -> a));
        List<ContentTag> contentTags = new ArrayList<>();
        for (ProviderTag pt : tags) {
            if (pt.externalId() == null) continue;
            com.sitefilm.etl.domain.model.tag.Tag tag = byExternal.get(pt.externalId());
            if (tag == null || tag.getId() == null) continue;
            contentTags.add(new ContentTag(contentId, tag.getId(), pt.rank(), pt.isSpoiler()));
        }
        if (!contentTags.isEmpty()) {
            anilistRelationshipsService.saveContentTags(contentTags);
        }
    }

    private void saveContentPersons(AnilistLoadContext context, Long contentId) {
        List<ProviderStaffEdge> staffEdges = context.staffEdges();
        List<ProviderCharacterEdge> characterEdges = context.characterEdges();
        Set<PersonRef> savedPersons = context.savedPersons();
        Set<CharacterRef> savedCharacters = context.savedCharacters();
        if (savedPersons == null) return;
        Map<Long, PersonRef> personByExternal = savedPersons.stream()
                .collect(Collectors.toMap(PersonRef::externalId, Function.identity(), (a, b) -> a));
        Map<Long, CharacterRef> characterByExternal = savedCharacters == null
                ? Collections.emptyMap()
                : savedCharacters.stream()
                        .collect(Collectors.toMap(CharacterRef::externalId, Function.identity(), (a, b) -> a));
        List<ContentPerson> contentPersons = new ArrayList<>();
        short actorsCareerId = resolveActorsCareerId();
        short order = 0;
        if (staffEdges != null) {
            for (ProviderStaffEdge edge : staffEdges) {
                if (edge.externalId() == null) continue;
                PersonRef ref = personByExternal.get(edge.externalId());
                if (ref == null || ref.id() == null) continue;
                contentPersons.add(new ContentPerson(contentId, ref.id(), actorsCareerId, edge.role(), (short) (order++ + 1000)));
            }
        }
        if (characterEdges != null) {
            for (ProviderCharacterEdge edge : characterEdges) {
                if (edge.voiceActorExternalIds() == null) continue;
                CharacterRef characterRef = edge.character() != null && edge.character().externalId() != null
                        ? characterByExternal.get(edge.character().externalId()) : null;
                Long characterId = characterRef != null ? characterRef.id() : null;
                for (Long vaId : edge.voiceActorExternalIds()) {
                    PersonRef ref = personByExternal.get(vaId);
                    if (ref == null || ref.id() == null) continue;
                    contentPersons.add(new ContentPerson(
                            contentId, ref.id(), actorsCareerId, null, (short) order++, characterId
                    ));
                }
            }
        }
        if (!contentPersons.isEmpty()) {
            relationshipsRepositoryService.save(new RelationshipsAggregatedData(
                    Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), contentPersons));
        }
    }

    private short resolveActorsCareerId() {
        return 4;
    }
}
