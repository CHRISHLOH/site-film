package com.sitefilm.etl.application.usecase;

import com.sitefilm.etl.domain.model.provider.anilist.AnilistDictionariesProvider;
import com.sitefilm.etl.infrastructure.provider.anilist.adapter.AnilistDictionariesAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AnilistDictionariesLoadUseCase {

    private final AnilistDictionariesAdapter adapter;

    public AnilistDictionariesLoadUseCase(AnilistDictionariesAdapter adapter) {
        this.adapter = adapter;
    }

    public AnilistDictionariesProvider loadDictionaries() {
        AnilistDictionariesProvider dictionaries = adapter.fetchDictionaries();
        return dictionaries;
    }
}