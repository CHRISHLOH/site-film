package com.sitefilm.etl.domain.model.provider;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.person.DataPersonTranslation;
import com.sitefilm.etl.domain.model.person.Gender;

import java.time.LocalDate;
import java.util.List;

public record ProviderPerson(
        String name,
        LocalDate birthDate,
        LocalDate deathDate,
        Gender gender,
        String birthPlace,
        CareerType knownAs,
        Long externalId,
        Source source,
        List<DataPersonTranslation> personTranslations
) {
}