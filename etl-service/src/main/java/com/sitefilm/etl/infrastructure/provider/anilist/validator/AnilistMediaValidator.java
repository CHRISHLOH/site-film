package com.sitefilm.etl.infrastructure.provider.anilist.validator;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.CoverImage;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Media;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Title;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Objects;

@Component
public class AnilistMediaValidator {

    public ValidatedMedia validateResponseAndGet(Media media) {
        if (media == null) {
            throw new ContentValidationException("media is null");
        }
        Long id = media.id();
        if (id == null) {
            throw new ContentValidationException("media id is null");
        }
        Title title = media.title();
        if (title == null
                || (isBlank(title.romaji()) && isBlank(title.english()) && isBlank(title.nativeName()))) {
            throw new ContentValidationException("media title is null or blank for id=" + id);
        }
        String coverImageUrl = resolveCoverImageUrl(media.coverImage());
        return new ValidatedMedia(
                id,
                media.idMal(),
                title,
                media.description(),
                media.format(),
                media.status(),
                media.episodes(),
                media.duration(),
                media.startDate(),
                media.endDate(),
                media.season(),
                media.seasonYear(),
                media.countryOfOrigin(),
                media.source(),
                media.isAdult(),
                Objects.requireNonNullElseGet(media.genres(), Collections::emptyList),
                Objects.requireNonNullElseGet(media.synonyms(), Collections::emptyList),
                media.averageScore(),
                media.popularity(),
                media.siteUrl(),
                coverImageUrl,
                media.bannerImage(),
                media.trailer(),
                Objects.requireNonNullElseGet(media.tags(), Collections::emptyList),
                media.studios(),
                media.characters(),
                media.staff()
        );
    }

    public ValidatedMedia validateConnectionsOnly(Media media) {
        if (media == null) {
            throw new ContentValidationException("media is null (phase 2)");
        }
        Long id = media.id();
        if (id == null) {
            throw new ContentValidationException("media id is null (phase 2)");
        }
        return new ValidatedMedia(
                id, null, null, null, null, null, null, null, null, null,
                null, null, null, null, false,
                Collections.emptyList(), Collections.emptyList(),
                null, null, null, null, null, null,
                Collections.emptyList(), null, media.characters(), media.staff()
        );
    }

    private String resolveCoverImageUrl(CoverImage coverImage) {
        if (coverImage == null) return null;
        if (coverImage.extraLarge() != null) return coverImage.extraLarge();
        if (coverImage.large() != null) return coverImage.large();
        return coverImage.medium();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
