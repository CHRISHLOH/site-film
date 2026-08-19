package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.character.Character;
import com.sitefilm.etl.domain.model.character.CharacterIds;
import com.sitefilm.etl.domain.port.repository.CharacterRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.BatchFallbackHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CharacterPersistenceService {
    private final CharacterRepositoryPort repository;
    private final CharacterFallbackService fallbackService;
    private final BatchFallbackHelper batchFallbackHelper;

    public CharacterPersistenceService(CharacterRepositoryPort repository,
                                       CharacterFallbackService fallbackService,
                                       BatchFallbackHelper batchFallbackHelper) {
        this.repository = repository;
        this.fallbackService = fallbackService;
        this.batchFallbackHelper = batchFallbackHelper;
    }

    @Transactional
    public Set<Character> save(List<Character> characters) {
        if (characters == null || characters.isEmpty()) {
            return Collections.emptySet();
        }
        Map<Long, Character> characterMap = characters.stream()
                .collect(Collectors.toMap(Character::getExternalId, c -> c));
        List<Long> externalIds = characters.stream().map(Character::getExternalId).toList();
        batchFallbackHelper.saveBatchWithFallback(
                characters,
                repository::saveCharacters,
                fallbackService::saveOneCharacterSafely
        );
        List<CharacterIds> saved = repository.getCharactersWithIds(externalIds);
        saved.forEach(c -> {
            Character character = characterMap.get(c.externalId());
            if (character != null) {
                character.setId(c.id());
            }
        });
        return new HashSet<>(characterMap.values());
    }
}
