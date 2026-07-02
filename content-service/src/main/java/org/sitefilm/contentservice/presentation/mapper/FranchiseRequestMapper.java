package org.sitefilm.contentservice.presentation.mapper;

import org.mapstruct.Mapper;
import org.sitefilm.contentservice.application.dto.franchise.CreateFranchiseCommand;
import org.sitefilm.contentservice.application.dto.franchise.UpdateFranchiseCommand;
import org.sitefilm.contentservice.presentation.dto.request.FranchiseRequest;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FranchiseRequestMapper {

    CreateFranchiseCommand toCreateCommand(FranchiseRequest request);

    default UpdateFranchiseCommand toUpdateCommand(FranchiseRequest request) {
        if (request == null) return null;
        return new UpdateFranchiseCommand(
                request.code(),
                request.parentFranchiseId(),
                request.sortOrder(),
                request.posterUrl(),
                request.externalId(),
                request.source(),
                toTranslations(request.translations()),
                toWatchOrders(request.watchOrders())
        );
    }

    default List<CreateFranchiseCommand.FranchiseTranslationInput> toTranslations(
            List<FranchiseRequest.TranslationInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateFranchiseCommand.FranchiseTranslationInput(
                        i.locale(), i.name(), i.description(), i.tagline()))
                .toList();
    }

    default List<CreateFranchiseCommand.WatchOrderInput> toWatchOrders(
            List<FranchiseRequest.WatchOrderInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateFranchiseCommand.WatchOrderInput(
                        i.code(), i.name(), i.description(), toOrderItems(i.items())))
                .toList();
    }

    default List<CreateFranchiseCommand.WatchOrderItemInput> toOrderItems(
            List<FranchiseRequest.OrderItemInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateFranchiseCommand.WatchOrderItemInput(
                        i.contentId(), i.position(), i.isOptional(), i.notes()))
                .toList();
    }
}