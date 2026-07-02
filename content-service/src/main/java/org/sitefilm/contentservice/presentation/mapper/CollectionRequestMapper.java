package org.sitefilm.contentservice.presentation.mapper;

import org.mapstruct.Mapper;
import org.sitefilm.contentservice.application.dto.collection.CreateCollectionCommand;
import org.sitefilm.contentservice.application.dto.collection.UpdateCollectionCommand;
import org.sitefilm.contentservice.presentation.dto.request.CollectionRequest;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CollectionRequestMapper {

    CreateCollectionCommand toCreateCommand(CollectionRequest request);

    default UpdateCollectionCommand toUpdateCommand(CollectionRequest request) {
        if (request == null) return null;
        return new UpdateCollectionCommand(
                request.code(),
                request.posterUrl(),
                request.displayOrder(),
                request.externalId(),
                request.source(),
                toTranslations(request.translations()),
                toItems(request.items())
        );
    }

    default List<CreateCollectionCommand.CollectionTranslationInput> toTranslations(
            List<CollectionRequest.TranslationInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateCollectionCommand.CollectionTranslationInput(
                        i.locale(), i.name(), i.description()))
                .toList();
    }

    default List<CreateCollectionCommand.CollectionItemInput> toItems(
            List<CollectionRequest.ItemInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateCollectionCommand.CollectionItemInput(i.contentId(), i.displayOrder()))
                .toList();
    }
}