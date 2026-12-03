package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.ref.ContentCharacter;

import java.util.List;

public interface ContentCharacterRepositoryPort {
    void saveContentCharacters(List<ContentCharacter> contentCharacters);
    void saveOneContentCharacter(ContentCharacter contentCharacter);
}
