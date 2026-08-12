package com.sitefilm.etl.application.strategies.context;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.person.PersonIds;
import com.sitefilm.etl.domain.model.person.PersonRef;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderRole;
import lombok.With;

import java.util.List;
import java.util.Map;
import java.util.Set;

@With
public record ContentLoadContext(
        LoadContentType loadContentType,
        Long externalId,
        ProviderCredits credits,
        Content content,
        Long savedContentId,
        List<Person> newPersons,
        List<PersonIds> existingPersonIds,
        Set<PersonRef> savedPersons,
        Map<Long, List<ProviderRole>> personRoles,
        SeriesExtras seriesExtras
){
    public static ContentLoadContext start(Long externalId, LoadContentType loadContentType) {
        return new ContentLoadContext(loadContentType, externalId, null, null, null, null, null, null, null, null);
    }

    public ContentLoadContext withFetchedContent(ProviderCredits credits, Content content) {
        return withCredits(credits).withContent(content);
    }

    public ContentLoadContext withFetchedPersons(Map<Long, List<ProviderRole>> personRoles,
                                                   List<Person> newPersons,
                                                   List<PersonIds> existingPersonIds,
                                                   Map<Long, Map<Long, List<ProviderRole>>> episodeRoles) {
        SeriesExtras extras = (episodeRoles == null || episodeRoles.isEmpty())
                ? null
                : new SeriesExtras(episodeRoles);
        return withPersonRoles(personRoles)
                .withNewPersons(newPersons)
                .withExistingPersonIds(existingPersonIds)
                .withSeriesExtras(extras);
    }
}
