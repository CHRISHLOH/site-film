package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.ref.ContentCharacter;
import com.sitefilm.etl.domain.model.ref.ContentStudio;
import com.sitefilm.etl.domain.model.ref.ContentTag;
import com.sitefilm.etl.domain.port.repository.ContentCharacterRepositoryPort;
import com.sitefilm.etl.domain.port.repository.ContentStudioRepositoryPort;
import com.sitefilm.etl.domain.port.repository.ContentTagRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.BatchFallbackHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AnilistRelationshipsRepositoryService {
    private final ContentCharacterRepositoryPort characterRepository;
    private final ContentStudioRepositoryPort studioRepository;
    private final ContentTagRepositoryPort tagRepository;
    private final AnilistRelationshipFallbackService fallbackService;
    private final BatchFallbackHelper batchFallbackHelper;

    public AnilistRelationshipsRepositoryService(ContentCharacterRepositoryPort characterRepository,
                                                  ContentStudioRepositoryPort studioRepository,
                                                  ContentTagRepositoryPort tagRepository,
                                                  AnilistRelationshipFallbackService fallbackService,
                                                  BatchFallbackHelper batchFallbackHelper) {
        this.characterRepository = characterRepository;
        this.studioRepository = studioRepository;
        this.tagRepository = tagRepository;
        this.fallbackService = fallbackService;
        this.batchFallbackHelper = batchFallbackHelper;
    }

    @Transactional
    public void saveContentCharacters(List<ContentCharacter> contentCharacters) {
        batchFallbackHelper.saveBatchWithFallback(
                contentCharacters,
                characterRepository::saveContentCharacters,
                fallbackService::saveOneContentCharacterSafely
        );
    }

    @Transactional
    public void saveContentStudios(List<ContentStudio> contentStudios) {
        batchFallbackHelper.saveBatchWithFallback(
                contentStudios,
                studioRepository::saveContentStudios,
                fallbackService::saveOneContentStudioSafely
        );
    }

    @Transactional
    public void saveContentTags(List<ContentTag> contentTags) {
        batchFallbackHelper.saveBatchWithFallback(
                contentTags,
                tagRepository::saveContentTags,
                fallbackService::saveOneContentTagSafely
        );
    }
}
