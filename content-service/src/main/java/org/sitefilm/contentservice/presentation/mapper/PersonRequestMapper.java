package org.sitefilm.contentservice.presentation.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.application.dto.person.CreatePersonCommand;
import org.sitefilm.contentservice.application.dto.person.UpdatePersonCommand;
import org.sitefilm.contentservice.domain.enums.Gender;
import org.sitefilm.contentservice.domain.enums.Source;
import org.sitefilm.contentservice.presentation.dto.request.CreatePersonRequest;
import org.sitefilm.contentservice.presentation.dto.request.UpdatePersonRequest;

import java.util.List;

@Component
public class PersonRequestMapper {

    public CreatePersonCommand toCreateCommand(CreatePersonRequest req) {
        return new CreatePersonCommand(
                req.originalName(),
                req.birthDate(),
                req.deathDate(),
                parseEnum(req.gender(), Gender.class),
                req.birthPlace(),
                req.knownAs(),
                req.photoUrl(),
                req.externalId(),
                parseEnum(req.source(), Source.class),
                toTranslationInputs(req.translations())
        );
    }

    public UpdatePersonCommand toUpdateCommand(UpdatePersonRequest req) {
        return new UpdatePersonCommand(
                req.originalName(),
                req.birthDate(),
                req.deathDate(),
                parseEnum(req.gender(), Gender.class),
                req.birthPlace(),
                req.knownAs(),
                req.photoUrl(),
                req.externalId(),
                parseEnum(req.source(), Source.class),
                toTranslationInputs(req.translations())
        );
    }

    private List<CreatePersonCommand.PersonTranslationInput> toTranslationInputs(
            List<CreatePersonRequest.TranslationInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreatePersonCommand.PersonTranslationInput(
                        i.locale(), i.localeName(), i.biography()))
                .toList();
    }

    private <E extends Enum<E>> E parseEnum(String value, Class<E> type) {
        if (value == null || value.isBlank()) return null;
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown " + type.getSimpleName() + " value: " + value);
        }
    }
}