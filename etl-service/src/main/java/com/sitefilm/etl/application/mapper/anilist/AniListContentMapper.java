package com.sitefilm.etl.application.mapper.anilist;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.AnimeDetails;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.AgeRating;
import com.sitefilm.etl.domain.model.content.enums.AnilistSeason;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.ref.ContentGenre;
import com.sitefilm.etl.domain.model.ref.ContentTag;
import com.sitefilm.etl.domain.port.repository.AnilistDictionaryPort;
import com.sitefilm.etl.domain.port.repository.ContentStatusRepositoryPort;
import com.sitefilm.etl.domain.port.repository.MediaFormatRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.CoverImage;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Date;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Media;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Tag;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Title;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Маппинг AniList Media в домен: Content + AnimeDetails + ContentTag.
 *
 * <p>Неизвестный формат/жанр/тег/страна пишутся в failed-record, при этом
 * контент собирается дальше: формат по умолчанию — SERIES, неизвестные
 * жанры/теги пропускаются, страна остаётся null.
 *
 * <p>Язык из страны не выводится: countries/spokenLanguages пусты,
 * originalLanguageId = null.
 */
@Component
public class AniListContentMapper {

    private static final Set<Short> MOVIE_FORMAT_IDS = Set.of((short) 1, (short) 2, (short) 9);

    private static final String ANIMATION_GENRE_CODE = "animation";

    private static final Pattern LINE_BREAK_TAG = Pattern.compile("(?i)<br\\s*/?>");
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]*>");
    private static final Pattern SPOILER_MARKER = Pattern.compile("~!|!~");

    private final AnilistDictionaryPort anilistDictionaryPort;
    private final MediaFormatRepositoryPort mediaFormatRepositoryPort;
    private final ContentStatusRepositoryPort contentStatusRepositoryPort;
    private final DictionaryRegistry dictionaryRegistry;
    private final FailedRecordFactory failedRecordFactory;
    private final FailedRecordsRepository failedRecordsRepository;

    public AniListContentMapper(AnilistDictionaryPort anilistDictionaryPort,
                                MediaFormatRepositoryPort mediaFormatRepositoryPort,
                                ContentStatusRepositoryPort contentStatusRepositoryPort,
                                DictionaryRegistry dictionaryRegistry,
                                FailedRecordFactory failedRecordFactory,
                                FailedRecordsRepository failedRecordsRepository) {
        this.anilistDictionaryPort = anilistDictionaryPort;
        this.mediaFormatRepositoryPort = mediaFormatRepositoryPort;
        this.contentStatusRepositoryPort = contentStatusRepositoryPort;
        this.dictionaryRegistry = dictionaryRegistry;
        this.failedRecordFactory = failedRecordFactory;
        this.failedRecordsRepository = failedRecordsRepository;
    }

    public AnilistMappedContent map(Media media) {
        Long externalId = media.id();

        Short mediaFormatId = mediaFormatRepositoryPort.resolveId(Source.ANILIST, media.format());
        ContentType contentType = resolveContentType(media, externalId, mediaFormatId);

        Short statusId = contentStatusRepositoryPort.resolveId(Source.ANILIST, media.status());
        Short originCountryId = resolveOriginCountryId(media, externalId);

        Content content = Content.builder()
                .externalId(externalId)
                .source(Source.ANILIST)
                .originalTitle(resolveOriginalTitle(media.title()))
                .contentType(contentType)
                .mediaFormatId(mediaFormatId)
                .statusId(statusId)
                .ageRating(media.isAdult() ? AgeRating.EIGHTEEN_PLUS : null)
                .isAdult(media.isAdult())
                .posterUrl(resolvePosterUrl(media.coverImage()))
                .originCountryId(originCountryId)
                .translations(List.of(new DataContentTranslation(
                        DBIso.ISO_EN.getCode(),
                        blankToNull(media.title() == null ? null : media.title().english()),
                        cleanHtml(media.description()),
                        null)))
                .genres(resolveGenres(media, externalId))
                .countries(Set.of())
                .spokenLanguages(Set.of())
                .originalLanguageId(null)
                .details(resolveDetails(media, contentType))
                .build();

        AnimeDetails animeDetails = resolveAnimeDetails(media);
        List<ContentTag> tags = resolveTags(media, externalId);

        return new AnilistMappedContent(content, animeDetails, tags);
    }

    private ContentType resolveContentType(Media media, Long externalId, Short mediaFormatId) {
        if (mediaFormatId == null) {
            if (hasText(media.format())) {
                saveUnknownDictionaryKey(externalId, DictionaryType.MEDIA_FORMAT, media.format());
            }
            return ContentType.SERIES;
        }
        return MOVIE_FORMAT_IDS.contains(mediaFormatId) ? ContentType.MOVIE : ContentType.SERIES;
    }

    private Short resolveOriginCountryId(Media media, Long externalId) {
        String isoCode = media.countryOfOrigin();
        if (!hasText(isoCode)) {
            return null;
        }
        Country canonical = dictionaryRegistry.getCountry(new Country(null, isoCode, Map.of()));
        if (canonical == null || canonical.getId() == null) {
            saveUnknownDictionaryKey(externalId, DictionaryType.COUNTRY, isoCode);
            return null;
        }
        return canonical.getId();
    }

    private String resolveOriginalTitle(Title title) {
        if (title == null) {
            return null;
        }
        return firstNonBlank(title.nativeName(), title.romaji(), title.english());
    }

    private String resolvePosterUrl(CoverImage coverImage) {
        if (coverImage == null) {
            return null;
        }
        if (hasText(coverImage.extraLarge())) {
            return coverImage.extraLarge();
        }
        return hasText(coverImage.large()) ? coverImage.large() : null;
    }

    private Set<ContentGenre> resolveGenres(Media media, Long externalId) {
        Set<ContentGenre> genres = new LinkedHashSet<>();
        Set<Short> addedGenreIds = new HashSet<>();
        short order = 1;

        for (String name : nullSafe(media.genres())) {
            if (!hasText(name)) {
                continue;
            }
            List<Short> genreIds = anilistDictionaryPort.genreIdsByName(name);
            if (genreIds.isEmpty()) {
                saveUnknownDictionaryKey(externalId, DictionaryType.GENRE, name);
                continue;
            }
            for (Short genreId : genreIds) {
                if (addedGenreIds.add(genreId)) {
                    genres.add(new ContentGenre(null, genreId, order++));
                }
            }
        }

        Short animationGenreId = anilistDictionaryPort.genreIdByCode(ANIMATION_GENRE_CODE);
        if (animationGenreId != null && addedGenreIds.add(animationGenreId)) {
            genres.add(new ContentGenre(null, animationGenreId, order));
        }
        return genres;
    }

    private List<ContentTag> resolveTags(Media media, Long externalId) {
        Map<Short, ContentTag> tags = new LinkedHashMap<>();

        for (Tag tag : nullSafe(media.tags())) {
            if (tag == null || tag.id() == null) {
                continue;
            }
            List<Short> tagIds = anilistDictionaryPort.tagIdsByAnilistId(tag.id());
            if (tagIds.isEmpty()) {
                saveUnknownDictionaryKey(externalId, DictionaryType.TAG, String.valueOf(tag.id()));
                continue;
            }
            Short rank = tag.rank() == null ? null : tag.rank().shortValue();
            for (Short tagId : tagIds) {
                mergeTag(tags, tagId, rank, tag.isMediaSpoiler());
            }
        }

        Short sourceTagId = anilistDictionaryPort.sourceTagId(media.source());
        if (sourceTagId != null) {
            mergeTag(tags, sourceTagId, null, false);
        }
        return new ArrayList<>(tags.values());
    }

    /**
     * Схлопывает теги с одинаковым каноническим id: content_tags имеет PK
     * (content_id, tag_id), поэтому дубли недопустимы. При совпадении берётся
     * максимальный непустой rank (null-safe, как GREATEST) и OR по спойлеру.
     */
    private static void mergeTag(Map<Short, ContentTag> tags, Short tagId, Short rank, Boolean isSpoiler) {
        tags.merge(
                tagId,
                new ContentTag(tagId, rank, isSpoiler),
                (existing, incoming) -> new ContentTag(
                        tagId,
                        maxRank(existing.rank(), incoming.rank()),
                        Boolean.TRUE.equals(existing.isSpoiler()) || Boolean.TRUE.equals(incoming.isSpoiler())));
    }

    private static Short maxRank(Short left, Short right) {
        if (left == null) {
            return right;
        }
        if (right == null) {
            return left;
        }
        return left >= right ? left : right;
    }

    private Details resolveDetails(Media media, ContentType contentType) {
        if (contentType == ContentType.MOVIE) {
            return new MovieDetails(
                    null,
                    null,
                    media.duration() == null ? null : media.duration().shortValue(),
                    toLocalDate(media.startDate()));
        }
        return new SeriesDetails(
                null,
                media.episodes(),
                toLocalDate(media.startDate()),
                toLocalDate(media.endDate()),
                null,
                media.duration(),
                List.of());
    }

    private AnimeDetails resolveAnimeDetails(Media media) {
        AnilistSeason season = AnilistSeason.fromAnilist(media.season());
        return new AnimeDetails(
                season == null ? null : season.getId(),
                media.seasonYear() == null ? null : media.seasonYear().shortValue());
    }

    private static LocalDate toLocalDate(Date date) {
        if (date == null || date.year() == null) {
            return null;
        }
        int month = date.month() == null ? 1 : date.month();
        int day = date.day() == null ? 1 : date.day();
        return LocalDate.of(date.year(), month, day);
    }

    /**
     * Убирает HTML-теги ({@code <br>} превращается в перенос строки),
     * спойлер-маркеры AniList ({@code ~!} / {@code !~}) и обрезает пробелы.
     */
    static String cleanHtml(String raw) {
        if (raw == null) {
            return null;
        }
        String withLineBreaks = LINE_BREAK_TAG.matcher(raw).replaceAll("\n");
        String withoutTags = HTML_TAG.matcher(withLineBreaks).replaceAll("");
        String withoutSpoilers = SPOILER_MARKER.matcher(withoutTags).replaceAll("");
        return withoutSpoilers.trim();
    }

    private void saveUnknownDictionaryKey(Long externalId, DictionaryType dictionaryType, String externalKey) {
        failedRecordsRepository.saveFailedRecord(
                failedRecordFactory.getUnknownDictionaryKeyFailedRecord(
                        EntityType.CONTENT, externalId, dictionaryType, externalKey));
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (hasText(value)) {
                return value;
            }
        }
        return null;
    }

    private static String blankToNull(String value) {
        return hasText(value) ? value : null;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static <T> List<T> nullSafe(List<T> values) {
        return values == null ? List.of() : values;
    }
}
