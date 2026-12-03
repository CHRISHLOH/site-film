package com.sitefilm.etl.infrastructure.provider.anilist.adapter;

import com.sitefilm.etl.domain.model.provider.anilist.AnilistDictionariesProvider;
import com.sitefilm.etl.domain.model.provider.anilist.CharacterRoles;
import com.sitefilm.etl.domain.model.provider.anilist.ExternalLinkSourcesProvider;
import com.sitefilm.etl.domain.model.provider.anilist.GenreAnilistProvider;
import com.sitefilm.etl.domain.model.provider.anilist.LinkType;
import com.sitefilm.etl.domain.model.provider.anilist.MediaFormatProvider;
import com.sitefilm.etl.domain.model.provider.anilist.MediaRelationsProvider;
import com.sitefilm.etl.domain.model.provider.anilist.MediaSeasonProvider;
import com.sitefilm.etl.domain.model.provider.anilist.MediaSourcesProvider;
import com.sitefilm.etl.domain.model.provider.anilist.MediaStatusProvider;
import com.sitefilm.etl.domain.model.provider.anilist.MediaTypeProvider;
import com.sitefilm.etl.domain.model.provider.anilist.TagAnilistProvider;
import com.sitefilm.etl.infrastructure.provider.anilist.client.RateLimitedAnilistClient;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.AnilistDictionariesResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiFunction;

@Slf4j
@Component
public class AnilistDictionariesAdapter {

    private final RateLimitedAnilistClient client;

    public AnilistDictionariesAdapter(RateLimitedAnilistClient client) {
        this.client = client;
    }

    public AnilistDictionariesProvider fetchDictionaries() {
        AnilistDictionariesResponse response = client.getDictionaries();
        AnilistDictionariesResponse.Data data = response.data();
        List<String> genres = data.genres();
        return new AnilistDictionariesProvider(
                new GenreAnilistProvider(genres == null ? new String[0] : genres.toArray(String[]::new)),
                mapTags(data.tags()),
                mapExternalLinks(data.externalLinkSources()),
                mapEnums(data.mediaTypes(), MediaTypeProvider::new),
                mapEnums(data.mediaFormats(), MediaFormatProvider::new),
                mapEnums(data.mediaStatuses(), MediaStatusProvider::new),
                mapEnums(data.mediaSeasons(), MediaSeasonProvider::new),
                mapEnums(data.mediaSources(), MediaSourcesProvider::new),
                mapEnums(data.mediaRelations(), MediaRelationsProvider::new),
                mapEnums(data.characterRoles(), CharacterRoles::new)
        );
    }

    private List<TagAnilistProvider> mapTags(List<AnilistDictionariesResponse.Tag> tags) {
        if (tags == null) {
            return List.of();
        }
        return tags.stream()
                .map(tag -> new TagAnilistProvider(tag.id(), tag.name(), tag.description()))
                .toList();
    }

    private List<ExternalLinkSourcesProvider> mapExternalLinks(
            List<AnilistDictionariesResponse.ExternalLinkSource> sources) {
        if (sources == null) {
            return List.of();
        }
        return sources.stream()
                .map(source -> new ExternalLinkSourcesProvider(
                        source.id(),
                        source.site(),
                        LinkType.fromType(source.type()),
                        source.url(),
                        source.icon()))
                .toList();
    }

    private <T> List<T> mapEnums(AnilistDictionariesResponse.EnumValues enumValues,
                                 BiFunction<String, String, T> mapper) {
        if (enumValues == null || enumValues.enumValues() == null) {
            return List.of();
        }
        return enumValues.enumValues().stream()
                .map(value -> mapper.apply(value.name(), value.description()))
                .toList();
    }
}