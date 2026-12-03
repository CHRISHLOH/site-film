package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.character.Character;
import com.sitefilm.etl.domain.model.character.CharacterIds;

import java.util.List;

public interface CharacterRepositoryPort {
    void saveCharacters(List<Character> characters);
    void saveOneCharacter(Character character);
    List<CharacterIds> getCharactersWithIds(List<Long> externalIds);
}
