package com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.content.enums.AgeRating;
import com.sitefilm.etl.domain.model.content.enums.ContentStatus;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;

import java.util.List;
import java.util.Set;

public record RawContentData(
        String originalTitle,
        ContentType contentType,
        ContentStatus status,
        Long externalId,
        Source source,
        AgeRating ageRating,
        String posterUrl,
        List<DataContentTranslation> translations,
        Details details,
        List<Genre> genreExternalIds,
        Set<Country> countryIsoCodes,
        Set<Language> languageIsoCodes,
        CreditsImported credits
) {
    public ProviderContent toProviderContent() {
        ProviderCredits providerCredits = new ProviderCredits(
                credits().cast().stream()
                        .map(c -> new ProviderCast(c.externalId(), c.character(), c.order()))
                        .toList(),
                credits().crew().stream()
                        .map(c -> new ProviderCrew(c.externalId(), c.department(), c.job()))
                        .toList()
        );
        return new ProviderContent(
                originalTitle(),
                contentType(),
                status(),
                externalId(),
                source(),
                ageRating(),
                posterUrl(),
                translations(),
                details(),
                genreExternalIds(),
                countryIsoCodes(),
                languageIsoCodes(),
                providerCredits
        );
    }
}
