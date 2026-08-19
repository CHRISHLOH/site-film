package com.sitefilm.etl.infrastructure.provider.anilist.mapper;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.AnimeDetails;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.enums.ContentStatus;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.content.enums.AgeRating;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.provider.AnilistMediaBundle;
import com.sitefilm.etl.domain.model.provider.ConnectionCursors;
import com.sitefilm.etl.domain.model.provider.ProviderCharacter;
import com.sitefilm.etl.domain.model.provider.ProviderCharacterEdge;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import com.sitefilm.etl.domain.model.provider.ProviderPerson;
import com.sitefilm.etl.domain.model.provider.ProviderStaffEdge;
import com.sitefilm.etl.domain.model.provider.ProviderStudio;
import com.sitefilm.etl.domain.model.provider.ProviderTag;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.CharacterEdge;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Characters;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Date;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.PageInfo;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Staff;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.StaffEdge;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.StudioEdge;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Studios;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Tag;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Trailer;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.VoiceActor;
import com.sitefilm.etl.infrastructure.provider.anilist.validator.ValidatedMedia;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class AnilistMediaMapper {

    private static final Source SOURCE = Source.ANILIST;
    private static final ContentType CONTENT_TYPE = ContentType.ANIME;

    public AnilistMediaBundle mapToBundle(ValidatedMedia media) {
        ProviderContent content = mapContent(media);
        List<ProviderCharacterEdge> characterEdges = mapCharacterEdges(media);
        List<ProviderStaffEdge> staffEdges = mapStaffEdges(media);
        List<ProviderPerson> persons = collectPersons(media);
        List<ProviderStudio> studios = mapStudios(media);
        List<ProviderTag> tags = mapTags(media);
        ConnectionCursors cursors = mapCursors(media);
        return new AnilistMediaBundle(content, characterEdges, staffEdges, persons, studios, tags, cursors);
    }

    public AnilistMediaBundle mapConnectionsOnly(ValidatedMedia media) {
        List<ProviderCharacterEdge> characterEdges = mapCharacterEdges(media);
        List<ProviderStaffEdge> staffEdges = mapStaffEdges(media);
        List<ProviderPerson> persons = collectPersons(media);
        ConnectionCursors cursors = mapCursors(media);
        return new AnilistMediaBundle(null, characterEdges, staffEdges, persons, null, null, cursors);
    }

    private ProviderContent mapContent(ValidatedMedia media) {
        String originalTitle = resolveOriginalTitle(media);
        List<DataContentTranslation> translations = mapTranslations(media);
        AnimeDetails details = mapAnimeDetails(media);
        List<Genre> genres = mapGenres(media);
        Set<Country> countries = mapCountries(media);
        Set<Language> languages = Collections.emptySet();
        ContentStatus status = mapStatus(media.status());
        return new ProviderContent(
                originalTitle, CONTENT_TYPE, status, media.id(), SOURCE,
                (AgeRating) null, media.coverImageUrl(),
                translations, details, genres, countries, languages, null
        );
    }

    private String resolveOriginalTitle(ValidatedMedia media) {
        if (media.title() == null) return null;
        if (isNotBlank(media.title().romaji())) return media.title().romaji();
        if (isNotBlank(media.title().english())) return media.title().english();
        return media.title().nativeName();
    }

    private List<DataContentTranslation> mapTranslations(ValidatedMedia media) {
        List<DataContentTranslation> translations = new ArrayList<>();
        String enTitle = media.title() != null ? media.title().english() : null;
        translations.add(new DataContentTranslation(
                DBIso.ISO_EN.getCode(), blankToNull(enTitle), blankToNull(media.description()), null));
        String jaTitle = media.title() != null ? media.title().nativeName() : null;
        translations.add(new DataContentTranslation(
                DBIso.ISO_JP.getCode(), blankToNull(jaTitle), null, null));
        return translations;
    }

    private AnimeDetails mapAnimeDetails(ValidatedMedia media) {
        Trailer trailer = media.trailer();
        return new AnimeDetails(
                media.episodes(), media.duration(), media.season(), media.seasonYear(),
                media.format(), media.source(),
                trailer != null ? trailer.id() : null,
                trailer != null ? trailer.site() : null,
                toLocalDate(media.startDate()), toLocalDate(media.endDate()),
                media.averageScore(), media.popularity()
        );
    }

    private LocalDate toLocalDate(Date date) {
        if (date == null || date.year() == null || date.month() == null || date.day() == null) {
            return null;
        }
        return LocalDate.of(date.year(), date.month(), date.day());
    }

    private List<Genre> mapGenres(ValidatedMedia media) {
        if (media.genres() == null || media.genres().isEmpty()) return Collections.emptyList();
        return media.genres().stream()
                .map(name -> new Genre(null, null, Map.of(DBIso.ISO_EN.getCode(), name)))
                .toList();
    }

    private Set<Country> mapCountries(ValidatedMedia media) {
        if (media.countryOfOrigin() == null || media.countryOfOrigin().isBlank()) {
            return Collections.emptySet();
        }
        Set<Country> countries = new HashSet<>();
        countries.add(new Country(null, media.countryOfOrigin(),
                Map.of(DBIso.ISO_EN.getCode(), media.countryOfOrigin())));
        return countries;
    }

    private ContentStatus mapStatus(String status) {
        if (status == null) return ContentStatus.UNKNOWN;
        return switch (status) {
            case "FINISHED" -> ContentStatus.ENDED;
            case "RELEASING" -> ContentStatus.RETURNING_SERIES;
            case "NOT_YET_RELEASED" -> ContentStatus.PLANNED;
            case "CANCELLED" -> ContentStatus.CANCELED;
            case "HIATUS" -> ContentStatus.RETURNING_SERIES;
            default -> ContentStatus.UNKNOWN;
        };
    }

    private static boolean isNotBlank(String s) {
        return s != null && !s.isBlank();
    }

    private static String blankToNull(String s) {
        return (s != null && !s.isBlank()) ? s : null;
    }

    private List<ProviderCharacterEdge> mapCharacterEdges(ValidatedMedia media) {
        Characters characters = media.characters();
        if (characters == null || characters.edges() == null) return Collections.emptyList();
        return characters.edges().stream()
                .filter(edge -> edge != null && edge.node() != null && edge.node().id() != null)
                .map(this::mapCharacterEdge)
                .toList();
    }

    private ProviderCharacterEdge mapCharacterEdge(CharacterEdge edge) {
        ProviderCharacter character = new ProviderCharacter(
                edge.node().id(),
                edge.node().name() != null ? edge.node().name().full() : null,
                edge.node().name() != null ? edge.node().name().nativeName() : null,
                edge.node().image() != null ? edge.node().image().large() : null,
                null
        );
        List<Long> voiceActorIds = edge.voiceActors() == null
                ? Collections.emptyList()
                : edge.voiceActors().stream()
                        .filter(va -> va != null && va.id() != null)
                        .map(VoiceActor::id)
                        .toList();
        return new ProviderCharacterEdge(character, edge.role(), voiceActorIds);
    }

    private List<ProviderStaffEdge> mapStaffEdges(ValidatedMedia media) {
        Staff staff = media.staff();
        if (staff == null || staff.edges() == null) return Collections.emptyList();
        return staff.edges().stream()
                .filter(edge -> edge != null && edge.node() != null && edge.node().id() != null)
                .map(edge -> new ProviderStaffEdge(edge.node().id(), edge.role()))
                .toList();
    }

    private List<ProviderPerson> collectPersons(ValidatedMedia media) {
        Set<Long> seen = new HashSet<>();
        List<ProviderPerson> persons = new ArrayList<>();
        collectVoiceActors(media, persons, seen);
        collectStaffPersons(media, persons, seen);
        return persons;
    }

    private void collectVoiceActors(ValidatedMedia media, List<ProviderPerson> persons, Set<Long> seen) {
        Characters characters = media.characters();
        if (characters == null || characters.edges() == null) return;
        for (CharacterEdge edge : characters.edges()) {
            if (edge == null || edge.voiceActors() == null) continue;
            for (VoiceActor va : edge.voiceActors()) {
                if (va == null || va.id() == null || !seen.add(va.id())) continue;
                persons.add(toProviderPerson(va.id(), va.name(), va.image()));
            }
        }
    }

    private void collectStaffPersons(ValidatedMedia media, List<ProviderPerson> persons, Set<Long> seen) {
        Staff staff = media.staff();
        if (staff == null || staff.edges() == null) return;
        for (StaffEdge edge : staff.edges()) {
            if (edge == null || edge.node() == null || edge.node().id() == null) continue;
            Long id = edge.node().id();
            if (!seen.add(id)) continue;
            persons.add(toProviderPerson(id, edge.node().name(), edge.node().image()));
        }
    }

    private ProviderPerson toProviderPerson(Long id,
                                             com.sitefilm.etl.infrastructure.provider.anilist.client.response.CharacterName name,
                                             com.sitefilm.etl.infrastructure.provider.anilist.client.response.CharacterImage image) {
        String fullName = name != null ? name.full() : null;
        String photoUrl = image != null ? image.large() : null;
        return new ProviderPerson(
                fullName, null, null, null, null, null,
                id, SOURCE, null
        );
    }

    private List<ProviderStudio> mapStudios(ValidatedMedia media) {
        Studios studios = media.studios();
        if (studios == null || studios.edges() == null) return Collections.emptyList();
        return studios.edges().stream()
                .filter(edge -> edge != null && edge.node() != null && edge.node().id() != null)
                .map(edge -> new ProviderStudio(edge.node().id(), edge.node().name(), edge.isMain()))
                .toList();
    }

    private List<ProviderTag> mapTags(ValidatedMedia media) {
        if (media.tags() == null) return Collections.emptyList();
        return media.tags().stream()
                .filter(tag -> tag != null && tag.id() != null)
                .map(tag -> new ProviderTag(tag.id(), tag.name(),
                        tag.rank() != null ? tag.rank().shortValue() : null,
                        tag.isMediaSpoiler()))
                .toList();
    }

    private ConnectionCursors mapCursors(ValidatedMedia media) {
        PageInfo charsPageInfo = media.characters() != null ? media.characters().pageInfo() : null;
        PageInfo staffPageInfo = media.staff() != null ? media.staff().pageInfo() : null;
        int charsCurrent = charsPageInfo != null && charsPageInfo.currentPage() != null ? charsPageInfo.currentPage() : 1;
        int charsLast = charsPageInfo != null && charsPageInfo.lastPage() != null ? charsPageInfo.lastPage() : 1;
        boolean charsHasNext = charsPageInfo != null && charsPageInfo.hasNextPage();
        int staffCurrent = staffPageInfo != null && staffPageInfo.currentPage() != null ? staffPageInfo.currentPage() : 1;
        int staffLast = staffPageInfo != null && staffPageInfo.lastPage() != null ? staffPageInfo.lastPage() : 1;
        boolean staffHasNext = staffPageInfo != null && staffPageInfo.hasNextPage();
        return new ConnectionCursors(media.id(),
                charsCurrent, charsLast, charsHasNext,
                staffCurrent, staffLast, staffHasNext);
    }
}
