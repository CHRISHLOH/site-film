package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.person.CreatePersonCommand;
import org.sitefilm.contentservice.application.dto.person.UpdatePersonCommand;
import org.sitefilm.contentservice.domain.person.Person;
import org.sitefilm.contentservice.domain.person.PersonTranslation;
import org.sitefilm.contentservice.domain.port.out.DeletePersonPort;
import org.sitefilm.contentservice.domain.port.out.LoadPersonPort;
import org.sitefilm.contentservice.domain.port.out.SavePersonPort;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PersonCommandService {

    private final LoadPersonPort loadPersonPort;
    private final SavePersonPort savePersonPort;
    private final DeletePersonPort deletePersonPort;

    public Person create(CreatePersonCommand cmd) {
        Person person = Person.builder()
                .originalName(cmd.originalName())
                .birthDate(cmd.birthDate())
                .deathDate(cmd.deathDate())
                .gender(cmd.gender())
                .birthPlace(cmd.birthPlace())
                .knownAs(cmd.knownAs())
                .photoUrl(cmd.photoUrl())
                .externalId(cmd.externalId())
                .source(cmd.source())
                .translations(toTranslations(cmd.translations()))
                .build();
        return savePersonPort.save(person);
    }

    public Person update(Long id, UpdatePersonCommand cmd) {
        Person existing = loadPersonPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Person", id));

        existing.setOriginalName(cmd.originalName());
        existing.setBirthDate(cmd.birthDate());
        existing.setDeathDate(cmd.deathDate());
        existing.setGender(cmd.gender());
        existing.setBirthPlace(cmd.birthPlace());
        existing.setKnownAs(cmd.knownAs());
        existing.setPhotoUrl(cmd.photoUrl());
        existing.setExternalId(cmd.externalId());
        existing.setSource(cmd.source());
        existing.replaceTranslations(toTranslations(cmd.translations()));

        return savePersonPort.save(existing);
    }

    public void delete(Long id) {
        deletePersonPort.deleteById(id);
    }

    private Set<PersonTranslation> toTranslations(List<CreatePersonCommand.PersonTranslationInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> PersonTranslation.builder()
                        .locale(i.locale())
                        .localeName(i.localeName())
                        .biography(i.biography())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}