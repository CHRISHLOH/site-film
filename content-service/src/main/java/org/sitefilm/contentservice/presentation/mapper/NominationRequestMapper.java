package org.sitefilm.contentservice.presentation.mapper;

import org.mapstruct.Mapper;
import org.sitefilm.contentservice.application.dto.award.CreateNominationCommand;
import org.sitefilm.contentservice.application.dto.award.UpdateNominationCommand;
import org.sitefilm.contentservice.presentation.dto.request.NominationRequest;

import java.util.List;

@Mapper(componentModel = "spring")
public interface NominationRequestMapper {

    CreateNominationCommand toCreateCommand(NominationRequest request);

    default UpdateNominationCommand toUpdateCommand(NominationRequest request) {
        if (request == null) return null;
        return new UpdateNominationCommand(
                request.categoryId(),
                request.contentId(),
                request.workTitle(),
                request.year(),
                request.editionNumber(),
                request.isWinner(),
                request.ceremonyDate(),
                request.notes(),
                toTranslations(request.translations()),
                toPersons(request.persons())
        );
    }

    default List<CreateNominationCommand.TranslationInput> toTranslations(
            List<NominationRequest.TranslationInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateNominationCommand.TranslationInput(
                        i.locale(), i.workTitle(), i.notes()))
                .toList();
    }

    default List<CreateNominationCommand.PersonInput> toPersons(List<NominationRequest.PersonInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateNominationCommand.PersonInput(
                        i.personId(), i.careerId(), i.displayOrder()))
                .toList();
    }
}