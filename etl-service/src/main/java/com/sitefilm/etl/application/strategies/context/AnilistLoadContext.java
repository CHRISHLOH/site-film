package com.sitefilm.etl.application.strategies.context;

import com.sitefilm.etl.domain.model.character.Character;
import com.sitefilm.etl.domain.model.character.CharacterRef;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.person.PersonRef;
import com.sitefilm.etl.domain.model.provider.AnilistMediaBundle;
import com.sitefilm.etl.domain.model.provider.ConnectionCursors;
import com.sitefilm.etl.domain.model.provider.ProviderCharacterEdge;
import com.sitefilm.etl.domain.model.provider.ProviderStaffEdge;
import com.sitefilm.etl.domain.model.provider.ProviderStudio;
import com.sitefilm.etl.domain.model.provider.ProviderTag;
import com.sitefilm.etl.domain.model.studio.Studio;
import com.sitefilm.etl.domain.model.tag.Tag;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import lombok.With;

import java.util.List;
import java.util.Set;

@With
public record AnilistLoadContext(
        LoadContentType loadContentType,
        Long externalId,
        AnilistMediaBundle bundle,
        Content content,
        Long savedContentId,
        List<Person> newPersons,
        Set<PersonRef> savedPersons,
        List<Character> newCharacters,
        Set<CharacterRef> savedCharacters,
        Set<Studio> savedStudios,
        Set<Tag> savedTags,
        List<ProviderCharacterEdge> characterEdges,
        List<ProviderStaffEdge> staffEdges,
        List<ProviderStudio> studios,
        List<ProviderTag> tags,
        Short totalConnectionRequest,
        boolean connectionsOnly
) {
    public static AnilistLoadContext start(AnilistMediaBundle bundle, LoadContentType loadContentType) {
        return new AnilistLoadContext(
                loadContentType,
                bundle.content() != null ? bundle.content().externalId() : bundle.cursors().animeId(),
                bundle,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                bundle.characterEdges(),
                bundle.staffEdges(),
                bundle.studios(),
                bundle.tags(),
                bundle.cursors(),
                bundle.content() == null
        );
    }

    public static AnilistLoadContext startConnections(AnilistMediaBundle bundle,
                                                       Set<PersonRef> savedPersons,
                                                       Set<CharacterRef> savedCharacters,
                                                       Set<Studio> savedStudios,
                                                       Set<Tag> savedTags,
                                                       Long savedContentId,
                                                       LoadContentType loadContentType) {
        return new AnilistLoadContext(
                loadContentType,
                bundle.cursors().animeId(),
                bundle,
                null,
                savedContentId,
                null,
                savedPersons,
                null,
                savedCharacters,
                savedStudios,
                savedTags,
                bundle.characterEdges(),
                bundle.staffEdges(),
                null,
                null,
                bundle.cursors(),
                true
        );
    }
}
