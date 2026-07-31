package com.sitefilm.etl.application.strategies.context;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.person.PersonIds;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderRole;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record ContentLoadContext(
        LoadContentType loadContentType,
        Long externalId,
        ProviderCredits credits,
        Content content,
        Long savedContentId,
        List<Person> newPersons,
        List<PersonIds> existingPersonIds,
        Set<Person> savedPersons,
        Map<Long, List<ProviderRole>> personRoles,
        Map<Long, Map<Long, List<ProviderRole>>> episodeRoles,
        Map<Long, Long> episodeDbIdByRef
){
    public static ContentLoadContext start(Long externalId, LoadContentType loadContentType) {
        return new ContentLoadContext(loadContentType, externalId, null, null, null, null, null, null, null, null, null);
    }

    public ContentLoadContext withFetchedContent(ProviderCredits credits, Content content) {
        return new ContentLoadContext (loadContentType, externalId, credits, content, savedContentId,
                newPersons, existingPersonIds, savedPersons, personRoles, episodeRoles, episodeDbIdByRef);
    }

    public ContentLoadContext withPersistedContent(Long savedContentId, Map<Long, Long> episodeDbIdByRef) {
        return new ContentLoadContext (loadContentType, externalId, credits, content, savedContentId,
                newPersons, existingPersonIds, savedPersons, personRoles, episodeRoles, episodeDbIdByRef);
    }

    public ContentLoadContext withFetchedPersons(Map<Long, List<ProviderRole>> personRoles,
                                                   List<Person> newPersons,
                                                   List<PersonIds> existingPersonIds,
                                                   Map<Long, Map<Long, List<ProviderRole>>> episodeRoles) {
        return new ContentLoadContext (loadContentType, externalId, credits, content, savedContentId,
                newPersons, existingPersonIds, savedPersons, personRoles, episodeRoles, episodeDbIdByRef);
    }

    public ContentLoadContext withSavedPersons(Set<Person> savedPersons) {
        return new ContentLoadContext (loadContentType, externalId, credits, content, savedContentId,
                newPersons, existingPersonIds, savedPersons, personRoles, episodeRoles, episodeDbIdByRef);
    }
}