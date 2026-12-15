package com.sitefilm.etl.application.mapper.anilist;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.AnimeDetails;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.AgeRating;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.model.failed.Stage;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AniListContentMapperTest {

    private static final long EXTERNAL_ID = 100L;
    private static final long TAG_EXTERNAL_ID = 101L;

    @Mock
    private AnilistDictionaryPort anilistDictionaryPort;

    @Mock
    private MediaFormatRepositoryPort mediaFormatRepositoryPort;

    @Mock
    private ContentStatusRepositoryPort contentStatusRepositoryPort;

    @Mock
    private DictionaryRegistry dictionaryRegistry;

    @Mock
    private FailedRecordFactory failedRecordFactory;

    @Mock
    private FailedRecordsRepository failedRecordsRepository;

    private AniListContentMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new AniListContentMapper(
                anilistDictionaryPort,
                mediaFormatRepositoryPort,
                contentStatusRepositoryPort,
                dictionaryRegistry,
                failedRecordFactory,
                failedRecordsRepository);

        lenient().when(mediaFormatRepositoryPort.resolveId(eq(Source.ANILIST), anyString()))
                .thenReturn((short) 3);
        lenient().when(contentStatusRepositoryPort.resolveId(eq(Source.ANILIST), anyString()))
                .thenReturn((short) 3);
        lenient().when(dictionaryRegistry.getCountry(any()))
                .thenAnswer(invocation -> {
                    Country country = invocation.getArgument(0);
                    if ("JP".equals(country.getIso_3166_1())) {
                        return new Country((short) 20, "JP", Map.of());
                    }
                    return null;
                });
        lenient().when(anilistDictionaryPort.genreIdsByName(anyString()))
                .thenReturn(List.of((short) 1));
        lenient().when(anilistDictionaryPort.genreIdByCode("animation"))
                .thenReturn((short) 16);
        lenient().when(anilistDictionaryPort.tagIdsByAnilistId(any()))
                .thenReturn(List.of((short) 50));
        lenient().when(anilistDictionaryPort.sourceTagId(anyString()))
                .thenReturn((short) 70);
    }

    @Test
    void movieFormatMapsToMovieWithMovieDetails() {
        when(mediaFormatRepositoryPort.resolveId(Source.ANILIST, "MOVIE")).thenReturn((short) 1);

        AnilistMappedContent mapped = mapper.map(new MediaBuilder().format("MOVIE").build());

        Content content = mapped.content();
        assertThat(content.getContentType()).isEqualTo(ContentType.MOVIE);
        assertThat(content.getMediaFormatId()).isEqualTo((short) 1);
        assertThat(content.getDetails()).isInstanceOf(MovieDetails.class);
        MovieDetails details = (MovieDetails) content.getDetails();
        assertThat(details.duration()).isEqualTo((short) 24);
        assertThat(details.releaseDate()).isEqualTo(LocalDate.of(2019, 10, 1));
    }

    @Test
    void tvFormatMapsToSeriesWithSeriesDetails() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder().build());

        Content content = mapped.content();
        assertThat(content.getContentType()).isEqualTo(ContentType.SERIES);
        assertThat(content.getDetails()).isInstanceOf(SeriesDetails.class);
        SeriesDetails details = (SeriesDetails) content.getDetails();
        assertThat(details.numberOfEpisodes()).isEqualTo(12);
        assertThat(details.firstAirDate()).isEqualTo(LocalDate.of(2019, 10, 1));
        assertThat(details.lastAirDate()).isEqualTo(LocalDate.of(2020, 1, 1));
        assertThat(details.averageEpisodeDuration()).isEqualTo(24);
        assertThat(details.seasons()).isEmpty();
    }

    @Test
    void musicFormatMapsToMovie() {
        when(mediaFormatRepositoryPort.resolveId(Source.ANILIST, "MUSIC")).thenReturn((short) 9);

        AnilistMappedContent mapped = mapper.map(new MediaBuilder().format("MUSIC").build());

        assertThat(mapped.content().getContentType()).isEqualTo(ContentType.MOVIE);
        assertThat(mapped.content().getDetails()).isInstanceOf(MovieDetails.class);
    }

    @Test
    void unknownFormatDefaultsToSeriesAndWritesFailedRecord() {
        when(mediaFormatRepositoryPort.resolveId(Source.ANILIST, "UNKNOWN")).thenReturn(null);
        FailedRecord record = failedRecord(DictionaryType.MEDIA_FORMAT, "UNKNOWN");
        when(failedRecordFactory.getUnknownDictionaryKeyFailedRecord(
                EntityType.CONTENT, EXTERNAL_ID, DictionaryType.MEDIA_FORMAT, "UNKNOWN"))
                .thenReturn(record);

        AnilistMappedContent mapped = mapper.map(new MediaBuilder().format("UNKNOWN").build());

        assertThat(mapped.content().getContentType()).isEqualTo(ContentType.SERIES);
        assertThat(mapped.content().getMediaFormatId()).isNull();
        verify(failedRecordsRepository).saveFailedRecord(record);
    }

    @Test
    void originalTitlePrefersNativeName() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .title(new Title("Romaji", "English", "ナルト"))
                .build());

        assertThat(mapped.content().getOriginalTitle()).isEqualTo("ナルト");
    }

    @Test
    void originalTitleFallsBackToRomajiWhenNativeBlank() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .title(new Title("Romaji", "English", "  "))
                .build());

        assertThat(mapped.content().getOriginalTitle()).isEqualTo("Romaji");
    }

    @Test
    void originalTitleFallsBackToEnglishWhenNativeAndRomajiBlank() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .title(new Title(null, "English", ""))
                .build());

        assertThat(mapped.content().getOriginalTitle()).isEqualTo("English");
    }

    @Test
    void knownCountrySetsOriginCountryId() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder().countryOfOrigin("JP").build());

        Content content = mapped.content();
        assertThat(content.getOriginCountryId()).isEqualTo((short) 20);
        assertThat(content.getCountries()).isEmpty();
        assertThat(content.getSpokenLanguages()).isEmpty();
        assertThat(content.getOriginalLanguageId()).isNull();
        verifyNoInteractions(failedRecordsRepository);
    }

    @Test
    void unknownCountryWritesFailedRecordAndSetsNull() {
        FailedRecord record = failedRecord(DictionaryType.COUNTRY, "ZZ");
        when(failedRecordFactory.getUnknownDictionaryKeyFailedRecord(
                EntityType.CONTENT, EXTERNAL_ID, DictionaryType.COUNTRY, "ZZ"))
                .thenReturn(record);

        AnilistMappedContent mapped = mapper.map(new MediaBuilder().countryOfOrigin("ZZ").build());

        assertThat(mapped.content().getOriginCountryId()).isNull();
        verify(failedRecordsRepository).saveFailedRecord(record);
    }

    @Test
    void adultMediaSetsEighteenPlusAgeRating() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder().adult(true).build());

        assertThat(mapped.content().getAgeRating()).isEqualTo(AgeRating.EIGHTEEN_PLUS);
        assertThat(mapped.content().getIsAdult()).isTrue();
    }

    @Test
    void nonAdultMediaHasNoAgeRating() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder().adult(false).build());

        assertThat(mapped.content().getAgeRating()).isNull();
        assertThat(mapped.content().getIsAdult()).isFalse();
    }

    @Test
    void posterPrefersExtraLarge() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .coverImage(new CoverImage("xl.jpg", "l.jpg", "m.jpg", "#fff"))
                .build());

        assertThat(mapped.content().getPosterUrl()).isEqualTo("xl.jpg");
    }

    @Test
    void posterFallsBackToLarge() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .coverImage(new CoverImage(null, "l.jpg", "m.jpg", "#fff"))
                .build());

        assertThat(mapped.content().getPosterUrl()).isEqualTo("l.jpg");
    }

    @Test
    void genresIncludeAnimationAutomatically() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .genres(new ArrayList<>(List.of("Action")))
                .build());

        assertThat(mapped.content().getGenres()).containsExactly(
                new ContentGenre(null, (short) 1, (short) 1),
                new ContentGenre(null, (short) 16, (short) 2));
    }

    @Test
    void unknownGenreWritesFailedRecordAndIsSkipped() {
        when(anilistDictionaryPort.genreIdsByName("Unknown")).thenReturn(List.of());
        FailedRecord record = failedRecord(DictionaryType.GENRE, "Unknown");
        when(failedRecordFactory.getUnknownDictionaryKeyFailedRecord(
                EntityType.CONTENT, EXTERNAL_ID, DictionaryType.GENRE, "Unknown"))
                .thenReturn(record);

        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .genres(new ArrayList<>(List.of("Unknown")))
                .build());

        assertThat(mapped.content().getGenres()).containsExactly(
                new ContentGenre(null, (short) 16, (short) 1));
        verify(failedRecordsRepository).saveFailedRecord(record);
    }

    @Test
    void nullGenreElementIsSkippedWithoutFailedRecord() {
        ArrayList<String> genres = new ArrayList<>();
        genres.add(null);
        genres.add("Action");

        AnilistMappedContent mapped = mapper.map(new MediaBuilder().genres(genres).build());

        assertThat(mapped.content().getGenres()).containsExactly(
                new ContentGenre(null, (short) 1, (short) 1),
                new ContentGenre(null, (short) 16, (short) 2));
        verifyNoInteractions(failedRecordsRepository);
    }

    @Test
    void tagsMapRankAndSpoilerFlag() {
        Tag tag = new Tag(TAG_EXTERNAL_ID, "Time Skip", 80, true);
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .tags(new ArrayList<>(List.of(tag)))
                .build());

        assertThat(mapped.tags()).contains(new ContentTag((short) 50, (short) 80, true));
    }

    @Test
    void tagWithoutRankMapsNullRank() {
        Tag tag = new Tag(TAG_EXTERNAL_ID, "Time Skip", null, false);
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .tags(new ArrayList<>(List.of(tag)))
                .build());

        assertThat(mapped.tags()).contains(new ContentTag((short) 50, null, false));
    }

    @Test
    void unknownTagWritesFailedRecordAndIsSkipped() {
        when(anilistDictionaryPort.tagIdsByAnilistId(TAG_EXTERNAL_ID)).thenReturn(List.of());
        FailedRecord record = failedRecord(DictionaryType.TAG, String.valueOf(TAG_EXTERNAL_ID));
        when(failedRecordFactory.getUnknownDictionaryKeyFailedRecord(
                EntityType.CONTENT, EXTERNAL_ID, DictionaryType.TAG, String.valueOf(TAG_EXTERNAL_ID)))
                .thenReturn(record);

        AnilistMappedContent mapped = mapper.map(new MediaBuilder().build());

        assertThat(mapped.tags())
                .noneMatch(tag -> tag.tagId().equals((short) 50));
        verify(failedRecordsRepository).saveFailedRecord(record);
    }

    @Test
    void mangaSourceAddsSourceTag() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder().source("MANGA").build());

        assertThat(mapped.tags()).contains(new ContentTag((short) 70, null, false));
    }

    @Test
    void animeSourceAddsNoTagAndNoFailedRecord() {
        when(anilistDictionaryPort.sourceTagId("ANIME")).thenReturn(null);

        AnilistMappedContent mapped = mapper.map(new MediaBuilder().source("ANIME").build());

        assertThat(mapped.tags())
                .noneMatch(tag -> tag.tagId().equals((short) 70));
        verifyNoInteractions(failedRecordsRepository);
    }

    @Test
    void sourceTagCollidingWithMediaTagIsMergedIntoOneCanonicalTag() {
        when(anilistDictionaryPort.tagIdsByAnilistId(TAG_EXTERNAL_ID)).thenReturn(List.of((short) 70));
        when(anilistDictionaryPort.sourceTagId("MANGA")).thenReturn((short) 70);

        Tag tag = new Tag(TAG_EXTERNAL_ID, "Manga", 80, false);
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .source("MANGA")
                .tags(new ArrayList<>(List.of(tag)))
                .build());

        assertThat(mapped.tags()).containsExactly(new ContentTag((short) 70, (short) 80, false));
    }

    @Test
    void severalAniListTagsMappingToSameCanonicalTagAreMergedWithMaxRankAndSpoilerOr() {
        when(anilistDictionaryPort.tagIdsByAnilistId(101L)).thenReturn(List.of((short) 50));
        when(anilistDictionaryPort.tagIdsByAnilistId(102L)).thenReturn(List.of((short) 50));
        when(anilistDictionaryPort.sourceTagId("ANIME")).thenReturn(null);

        List<Tag> tags = new ArrayList<>(List.of(
                new Tag(101L, "Idol Group", 40, false),
                new Tag(102L, "Virtual Reality", 90, true)));
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .source("ANIME")
                .tags(tags)
                .build());

        assertThat(mapped.tags()).containsExactly(new ContentTag((short) 50, (short) 90, true));
    }

    @Test
    void yearOnlyStartDateMapsToFirstJanuary() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .startDate(new Date(2000, null, null))
                .build());

        SeriesDetails details = (SeriesDetails) mapped.content().getDetails();
        assertThat(details.firstAirDate()).isEqualTo(LocalDate.of(2000, 1, 1));
    }

    @Test
    void descriptionHtmlAndSpoilerMarkersAreCleaned() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .description("<b>Hello</b><br>World ~!spoiler!~")
                .build());

        DataContentTranslation translation = mapped.content().getTranslations().get(0);
        assertThat(translation.locale()).isEqualTo(DBIso.ISO_EN.getCode());
        assertThat(translation.description()).isEqualTo("Hello\nWorld spoiler");
        assertThat(translation.title()).isEqualTo("Naruto");
        assertThat(translation.plotSummary()).isNull();
    }

    @Test
    void animeDetailsMapSeasonAndYear() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder()
                .season("WINTER")
                .seasonYear(2020)
                .build());

        AnimeDetails details = mapped.animeDetails();
        assertThat(details.releaseSeason()).isEqualTo((short) 1);
        assertThat(details.seasonYear()).isEqualTo((short) 2020);
    }

    @Test
    void statusAndSourceAreMapped() {
        AnilistMappedContent mapped = mapper.map(new MediaBuilder().build());

        assertThat(mapped.content().getExternalId()).isEqualTo(EXTERNAL_ID);
        assertThat(mapped.content().getSource()).isEqualTo(Source.ANILIST);
        assertThat(mapped.content().getStatusId()).isEqualTo((short) 3);
    }

    private static FailedRecord failedRecord(DictionaryType dictionaryType, String externalKey) {
        return new FailedRecord(
                null,
                EntityType.CONTENT,
                EXTERNAL_ID,
                Stage.DICTIONARY,
                "UnknownDictionaryKey",
                "Нет маппинга " + dictionaryType + " для ключа " + externalKey,
                "{}",
                null);
    }

    private static final class MediaBuilder {

        private Long id = EXTERNAL_ID;
        private Title title = new Title("Naruto", "Naruto", "ナルト");
        private String description = "Description";
        private String format = "TV";
        private String status = "FINISHED";
        private Integer episodes = 12;
        private Integer duration = 24;
        private Date startDate = new Date(2019, 10, 1);
        private Date endDate = new Date(2020, 1, 1);
        private String season = "FALL";
        private Integer seasonYear = 2019;
        private String countryOfOrigin = "JP";
        private String source = "MANGA";
        private boolean isAdult = false;
        private List<String> genres = new ArrayList<>(List.of("Action"));
        private CoverImage coverImage = new CoverImage("xl.jpg", "l.jpg", "m.jpg", "#fff");
        private List<Tag> tags = new ArrayList<>(List.of(new Tag(TAG_EXTERNAL_ID, "Time Skip", 80, false)));

        MediaBuilder format(String format) {
            this.format = format;
            return this;
        }

        MediaBuilder title(Title title) {
            this.title = title;
            return this;
        }

        MediaBuilder description(String description) {
            this.description = description;
            return this;
        }

        MediaBuilder countryOfOrigin(String countryOfOrigin) {
            this.countryOfOrigin = countryOfOrigin;
            return this;
        }

        MediaBuilder source(String source) {
            this.source = source;
            return this;
        }

        MediaBuilder adult(boolean adult) {
            this.isAdult = adult;
            return this;
        }

        MediaBuilder coverImage(CoverImage coverImage) {
            this.coverImage = coverImage;
            return this;
        }

        MediaBuilder genres(List<String> genres) {
            this.genres = genres;
            return this;
        }

        MediaBuilder tags(List<Tag> tags) {
            this.tags = tags;
            return this;
        }

        MediaBuilder startDate(Date startDate) {
            this.startDate = startDate;
            return this;
        }

        MediaBuilder season(String season) {
            this.season = season;
            return this;
        }

        MediaBuilder seasonYear(Integer seasonYear) {
            this.seasonYear = seasonYear;
            return this;
        }

        Media build() {
            return new Media(
                    id,
                    200L,
                    title,
                    description,
                    format,
                    status,
                    episodes,
                    duration,
                    startDate,
                    endDate,
                    season,
                    seasonYear,
                    countryOfOrigin,
                    source,
                    isAdult,
                    genres,
                    List.of(),
                    coverImage,
                    tags,
                    null,
                    null,
                    null);
        }
    }
}
