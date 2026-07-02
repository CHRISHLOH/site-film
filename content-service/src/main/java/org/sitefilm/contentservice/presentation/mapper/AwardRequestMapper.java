package org.sitefilm.contentservice.presentation.mapper;

import org.mapstruct.Mapper;
import org.sitefilm.contentservice.application.dto.award.CreateAwardCommand;
import org.sitefilm.contentservice.application.dto.award.UpdateAwardCommand;
import org.sitefilm.contentservice.presentation.dto.request.AwardRequest;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AwardRequestMapper {

    CreateAwardCommand toCreateCommand(AwardRequest request);

    default UpdateAwardCommand toUpdateCommand(AwardRequest request) {
        if (request == null) return null;
        return new UpdateAwardCommand(
                request.machineName(),
                request.logoUrl(),
                request.countryId(),
                request.foundedYear(),
                request.translations(),
                toCategoryInputs(request.categories())
        );
    }

    default List<CreateAwardCommand.CategoryInput> toCategoryInputs(List<AwardRequest.CategoryInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateAwardCommand.CategoryInput(i.machineName(), i.translations()))
                .toList();
    }
}