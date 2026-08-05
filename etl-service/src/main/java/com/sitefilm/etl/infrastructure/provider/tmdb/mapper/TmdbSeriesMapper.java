package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Episode;
import com.sitefilm.etl.domain.model.content.EpisodeCredit;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentStatus;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.enums.SeriesType;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.Cast;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.CreditsImported;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.Crew;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawContentData;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.GenreDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.RelationshipsCountryDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCastDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCrewDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.PersonsInMovieResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeCreditsDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.ValidatedSeries;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class TmdbSeriesMapper {
    private static final ContentType CONTENT_TYPE = ContentType.SERIES;
    private static final Source SOURCE = Source.TMDB;
    private final ContentTranslationSeriesMapper translationMapper;

    public TmdbSeriesMapper(ContentTranslationSeriesMapper translationMapper) {
        this.translationMapper = translationMapper;
    }

    public RawContentData fetchDetails(ValidatedSeries series) {
        List<DataContentTranslation> contentTranslations = translationMapper.aggregate(
                series.seriesTranslations() == null ? null : series.seriesTranslations().getSeriesTranslations(),
                series.name(),
                series.overview());
        SeriesDetails seriesDetails = mapSeriesDetails(series);
        List<Genre> genres = genresReferenceMapping(series.genres());
        Set<Country> countries = countriesReferenceMapping(series.countries());
        Set<Language> languages = languagesReferenceMapping(series.languages());
        CreditsImported credits = combineSeriesAndSeasonCredits(series.seriesCredits(), series.seasonCredits());
        return new RawContentData(
                series.originalName(),
                CONTENT_TYPE,
                ContentStatus.getByStatusName(series.status()),
                series.externalId(),
                SOURCE,
                null,
                contentTranslations,
                seriesDetails,
                genres,
                countries,
                languages,
                credits
        );
    }

    private SeriesDetails mapSeriesDetails(ValidatedSeries series) {
        List<Season> seasons = mapSeasons(series.seasons(), series.episodesBySeason(),
                series.seasonTranslations(), series.episodeDetails());
        return new SeriesDetails(
                series.numberOfSeasons(),
                series.numberOfEpisodes(),
                series.firstAirDate(),
                series.lastAirDate(),
                SeriesType.toDb(series.type()),
                seasons
        );
    }

    private List<Season> mapSeasons(List<SeasonDto> seasons,
                                     Map<Integer, List<EpisodeDto>> episodesBySeason,
                                     Map<Integer, SeriesTranslations> seasonTranslations,
                                     Map<Long, EpisodeDetailsResponse> episodeDetails) {
        return seasons.stream()
                .map(season -> {
                    Integer seasonNumber = season.getSeasonNumber();
                    List<EpisodeDto> episodeDtos = episodesBySeason.getOrDefault(seasonNumber, Collections.emptyList());
                    List<Episode> episodes = episodeDtos.stream()
                            .map(ep -> mapEpisode(ep, episodeDetails))
                            .toList();
                    SeriesTranslations translations = seasonTranslations.get(seasonNumber);
                    List<DataContentTranslation> seasonTranslationList = translationMapper.aggregate(
                            translations == null ? null : translations.getSeriesTranslations(),
                            season.getName(),
                            season.getOverview());
                    return new Season(
                            seasonNumber,
                            season.getEpisodeCount(),
                            season.getAirDate(),
                            season.getName(),
                            season.getOverview(),
                            seasonTranslationList,
                            episodes
                    );
                })
                .toList();
    }

    private Episode mapEpisode(EpisodeDto episodeDto, Map<Long, EpisodeDetailsResponse> episodeDetails) {
        EpisodeDetailsResponse details = episodeDetails != null
                ? episodeDetails.get(episodeDto.getExternalId())
                : null;
        List<EpisodeCredit> credits = new ArrayList<>();
        List<DataContentTranslation> episodeTranslations;
        if (details != null) {
            collectGuestStars(details.getCredits(), credits);
            collectCrew(details.getCredits(), credits);
            episodeTranslations = translationMapper.aggregate(
                    details.getTranslations() == null ? null : details.getTranslations().getSeriesTranslations(),
                    details.getName(),
                    details.getOverview());
        } else {
            collectGuestStars(episodeDto, credits);
            collectCrew(episodeDto, credits);
            episodeTranslations = translationMapper.aggregate(
                    episodeDto.getTranslations() == null ? null : episodeDto.getTranslations().getSeriesTranslations(),
                    episodeDto.getName(),
                    episodeDto.getOverview());
        }
        return new Episode(
                episodeDto.getExternalId(),
                episodeDto.getEpisodeNumber(),
                episodeDto.getSeasonNumber(),
                episodeDto.getName(),
                episodeDto.getOverview(),
                episodeDto.getAirDate(),
                episodeDto.getRuntime(),
                episodeDto.getEpisodeType(),
                credits,
                episodeTranslations
        );
    }

    private void collectGuestStars(EpisodeCreditsDto credits, List<EpisodeCredit> target) {
        if (credits == null || credits.getGuestStars() == null) return;
        for (PersonCastDto g : credits.getGuestStars()) {
            target.add(new EpisodeCredit(g.getExternalId(), g.getCharacter(), g.getOrder(), null, null, true));
        }
    }

    private void collectCrew(EpisodeCreditsDto credits, List<EpisodeCredit> target) {
        if (credits == null || credits.getCrew() == null) return;
        for (PersonCrewDto c : credits.getCrew()) {
            target.add(new EpisodeCredit(c.getExternalId(), null, null, c.getDepartment(), c.getJob(), false));
        }
    }

    private void collectGuestStars(EpisodeDto episodeDto, List<EpisodeCredit> target) {
        if (episodeDto.getGuestStars() == null) return;
        for (PersonCastDto g : episodeDto.getGuestStars()) {
            target.add(new EpisodeCredit(g.getExternalId(), g.getCharacter(), g.getOrder(), null, null, true));
        }
    }

    private void collectCrew(EpisodeDto episodeDto, List<EpisodeCredit> target) {
        if (episodeDto.getCrew() == null) return;
        for (PersonCrewDto c : episodeDto.getCrew()) {
            target.add(new EpisodeCredit(c.getExternalId(), null, null, c.getDepartment(), c.getJob(), false));
        }
    }

    private CreditsImported combineSeriesAndSeasonCredits(
            PersonsInMovieResponseDto seriesCredits,
            Map<Integer, PersonsInMovieResponseDto> seasonCredits) {
        Set<Cast> castSet = new LinkedHashSet<>();
        Set<Crew> crewSet = new LinkedHashSet<>();
        Stream.of(seriesCredits)
                .filter(Objects::nonNull)
                .forEach(sc -> {
                    addCast(sc.getCast(), castSet);
                    addCrew(sc.getCrew(), crewSet);
                });
        if (seasonCredits != null) {
            seasonCredits.values().stream()
                    .filter(Objects::nonNull)
                    .forEach(sc -> {
                        addCast(sc.getCast(), castSet);
                        addCrew(sc.getCrew(), crewSet);
                    });
        }
        return new CreditsImported(new ArrayList<>(castSet), new ArrayList<>(crewSet));
    }

    private void addCast(List<PersonCastDto> cast, Set<Cast> target) {
        if (cast == null) return;
        cast.stream().filter(c -> c != null && c.getExternalId() != null)
                .forEach(c -> target.add(new Cast(c.getExternalId(), c.getCharacter(), c.getOrder())));
    }

    private void addCrew(List<PersonCrewDto> crew, Set<Crew> target) {
        if (crew == null) return;
        crew.stream().filter(c -> c != null && c.getExternalId() != null)
                .forEach(c -> target.add(new Crew(c.getExternalId(), c.getDepartment(), c.getJob())));
    }

    private List<Genre> genresReferenceMapping(List<GenreDto> genres) {
        return genres.stream().map(dto -> new Genre(
                null,
                dto.getExternal_id(),
                Map.of(DBIso.ISO_EN.getCode(), dto.getName()))).toList();
    }

    private Set<Country> countriesReferenceMapping(Set<RelationshipsCountryDto> countries) {
        return countries.stream().map(dto -> new Country(
                null,
                dto.iso3166_1(),
                Map.of(DBIso.ISO_EN.getCode(), dto.name())
        )).collect(Collectors.toUnmodifiableSet());
    }

    private Set<Language> languagesReferenceMapping(Set<String> languages) {
        return languages.stream().map(iso -> new Language(
                null,
                iso,
                Collections.emptyMap()
        )).collect(Collectors.toUnmodifiableSet());
    }
}