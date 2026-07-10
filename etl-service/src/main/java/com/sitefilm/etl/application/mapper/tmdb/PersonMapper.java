package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCredits;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.domain.model.provider.ProviderPerson;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Stream;

@Component
public class PersonMapper {
    public List<Person> aggregateToDomain(List<ProviderPerson> importedPerson) {
        return importedPerson.stream().map(personImportDto ->
                Person.builder()
                        .name(personImportDto.name())
                        .birthDate(personImportDto.birthDate())
                        .deathDate(personImportDto.deathDate())
                        .gender(personImportDto.gender())
                        .birthPlace(personImportDto.birthPlace())
                        .knownAs(personImportDto.knownAs())
                        .photoUrl(null)
                        .externalId(personImportDto.externalId())
                        .source(personImportDto.source())
                        .personTranslation(personImportDto.personTranslations())
                        .build()).toList();
    }

    public List<Long> concatPersons(ProviderCredits credits) {
        return Stream.concat(
                        credits.cast().stream().map(ProviderCast::externalId),
                        credits.crew().stream().map(ProviderCrew::externalId)
                )
                .distinct()
                .toList();
    }
}