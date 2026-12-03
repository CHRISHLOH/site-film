package com.sitefilm.etl.application.strategies.anilist;

import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;
import com.sitefilm.etl.domain.model.character.Character;
import com.sitefilm.etl.domain.model.character.CharacterRef;
import com.sitefilm.etl.domain.model.provider.ProviderCharacterEdge;
import com.sitefilm.etl.infrastructure.persistense.anilist.CharacterPersistenceService;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class PersistAnilistCharacters implements AnilistLoadStep {

    private final CharacterPersistenceService characterPersistenceService;

    public PersistAnilistCharacters(CharacterPersistenceService characterPersistenceService) {
        this.characterPersistenceService = characterPersistenceService;
    }

    @Override
    public AnilistLoadContext execute(AnilistLoadContext context) {
        List<ProviderCharacterEdge> edges = context.characterEdges();
        if (edges == null || edges.isEmpty()) {
            return context.withSavedCharacters(context.savedCharacters() != null
                    ? context.savedCharacters() : Collections.emptySet());
        }
        List<Character> characters = edges.stream()
                .map(edge -> {
                    var pc = edge.character();
                    return new Character(
                            null, pc.externalId(), pc.originalName(), pc.nativeName(),
                            pc.imageUrl(), pc.description(),
                            com.sitefilm.etl.domain.model.Source.ANILIST,
                            null, null
                    );
                })
                .toList();
        Set<Character> saved = characterPersistenceService.save(characters);
        Set<CharacterRef> allRefs = new HashSet<>(context.savedCharacters() != null
                ? context.savedCharacters() : Collections.emptySet());
        saved.stream()
                .filter(c -> c.getId() != null)
                .map(c -> new CharacterRef(c.getId(), c.getExternalId()))
                .forEach(allRefs::add);
        return context.withNewCharacters(characters).withSavedCharacters(allRefs);
    }
}
