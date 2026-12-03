package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Episode;
import com.sitefilm.etl.domain.model.content.EpisodeCredit;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.AgeRating;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.enums.SeriesType;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.port.repository.ContentStatusRepositoryPort;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.CreditsImported;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawContentData;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.GenreDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.RelationshipsCountryDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.CreditsResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCastDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCrewDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.ContentRatingsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeCreditsDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.ValidatedSeries;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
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
    private final ContentStatusRepositoryPort contentStatusRepository;
    private final TmdbAgeRatingResolver ageRatingResolver;

    public TmdbSeriesMapper(ContentTranslationSeriesMapper translationMapper,
                            ContentStatusRepositoryPort contentStatusRepository,
                            TmdbAgeRatingResolver ageRatingResolver) {
        this.translationMapper = translationMapper;
        this.contentStatusRepository = contentStatusRepository;
        this.ageRatingResolver = ageRatingResolver;
    }

    public RawContentData fetchDetails(ValidatedSeries series) {
        List<DataContentTranslation> contentTranslations = translationMapper.aggregate(
                series.seriesTranslations() == null ? null : series.seriesTranslations().getSeriesTranslations(),
                series.name(),
                series.overview());
        Short statusId = contentStatusRepository.resolveId(SOURCE, series.status());
        SeriesDetails seriesDetails = mapSeriesDetails(series);
        List<Genre> genres = genresReferenceMapping(series.genres());
        Set<Country> countries = countriesReferenceMapping(series.countries());
        Set<Language> languages = languagesReferenceMapping(series.languages());
        CreditsImported credits = combineSeriesAndSeasonCredits(
                series.seriesCredits(),
                series.seasonDetails().values().stream()
                        .map(SeasonDetailsResponse::getCredits)
                        .toList());
        return new RawContentData(
                series.originalName(),
                CONTENT_TYPE,
                statusId,
                series.externalId(),
                SOURCE,
                resolveAgeRating(series),
                series.posterPath(),
                contentTranslations,
                seriesDetails,
                genres,
                countries,
                languages,
                credits,
                series.originalLanguage()
        );
    }

    private SeriesDetails mapSeriesDetails(ValidatedSeries series) {
        List<Season> seasons = mapSeasons(series.seasonDetails(), series.episodeDetails());
        return new SeriesDetails(
                series.numberOfSeasons(),
                series.numberOfEpisodes(),
                series.firstAirDate(),
                series.lastAirDate(),
                SeriesType.toDb(series.type()),
                averageEpisodeDuration(series.episodeRunTime()),
                seasons
        );
    }

    private AgeRating resolveAgeRating(ValidatedSeries series) {
        ContentRatingsResponse contentRatings = series.contentRatings();
        if (contentRatings == null || contentRatings.results() == null) {
            return null;
        }
        Map<String, String> certByCountry = new LinkedHashMap<>();
        for (ContentRatingsResponse.CountryRating country : contentRatings.results()) {
            if (country.iso31661() == null || country.rating() == null || country.rating().isBlank()) continue;
            certByCountry.putIfAbsent(country.iso31661(), country.rating().trim());
        }
        Set<String> productionCountries = series.countries().stream()
                .map(RelationshipsCountryDto::iso3166_1)
                .collect(Collectors.toSet());
        return ageRatingResolver.resolve(series.externalId(), certByCountry, productionCountries);
    }

    private Integer averageEpisodeDuration(List<Integer> runtimes) {
        if (runtimes == null || runtimes.isEmpty()) return null;
        java.util.OptionalDouble average = runtimes.stream()
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average();
        return average.isPresent() ? (int) Math.round(average.getAsDouble()) : null;
    }

    private List<Season> mapSeasons(Map<Integer, SeasonDetailsResponse> seasonDetails,
                                     Map<Long, EpisodeDetailsResponse> episodeDetails) {
        return seasonDetails.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> mapSeason(entry.getValue(), episodeDetails))
                .toList();
    }

    private Season mapSeason(SeasonDetailsResponse season, Map<Long, EpisodeDetailsResponse> episodeDetails) {
        List<Episode> episodes = new ArrayList<>();
        if (season.getEpisodes() != null) {
            for (EpisodeDto episodeDto : season.getEpisodes()) {
                if (episodeDto.getExternalId() == null) continue;
                EpisodeDetailsResponse details = episodeDetails.get(episodeDto.getExternalId());
                if (details == null) continue;
                episodes.add(mapEpisode(details, episodeDto.getEpisodeType()));
            }
        }
        List<DataContentTranslation> seasonTranslationList = translationMapper.aggregate(
                season.getTranslations() == null ? null : season.getTranslations().getSeriesTranslations(),
                season.getName(),
                season.getOverview());
        return new Season(
                season.getSeasonNumber(),
                season.getEpisodes() == null ? null : season.getEpisodes().size(),
                season.getAirDate(),
                season.getName(),
                season.getOverview(),
                season.getPosterPath(),
                seasonTranslationList,
                episodes
        );
    }

    private Episode mapEpisode(EpisodeDetailsResponse details, String episodeType) {
        List<EpisodeCredit> credits = new ArrayList<>();
        collectGuestStars(details.getCredits(), credits);
        collectCrew(details.getCredits(), credits);
        List<DataContentTranslation> episodeTranslations = translationMapper.aggregate(
                details.getTranslations() == null ? null : details.getTranslations().getSeriesTranslations(),
                details.getName(),
                details.getOverview());
        return new Episode(
                details.getExternalId(),
                details.getEpisodeNumber(),
                details.getSeasonNumber(),
                details.getName(),
                details.getOverview(),
                details.getAirDate(),
                details.getRuntime(),
                episodeType,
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

    private CreditsImported combineSeriesAndSeasonCredits(
            CreditsResponseDto seriesCredits,
            List<CreditsResponseDto> seasonCredits) {
        Map<String, ProviderCast> castMap = new LinkedHashMap<>();
        Map<String, ProviderCrew> crewMap = new LinkedHashMap<>();
        Stream.of(seriesCredits)
                .filter(Objects::nonNull)
                .forEach(sc -> {
                    addCast(sc.getCast(), castMap);
                    addCrew(sc.getCrew(), crewMap);
                });
        seasonCredits.stream()
                .filter(Objects::nonNull)
                .forEach(sc -> {
                    addCast(sc.getCast(), castMap);
                    addCrew(sc.getCrew(), crewMap);
                });
        return new CreditsImported(new ArrayList<>(castMap.values()), new ArrayList<>(crewMap.values()));
    }

    private void addCast(List<PersonCastDto> cast, Map<String, ProviderCast> target) {
        if (cast == null) return;
        cast.stream()
                .filter(c -> c != null && c.getExternalId() != null)
                .forEach(c -> {
                    String key = c.getExternalId() + "|" + (c.getCharacter() != null ? c.getCharacter() : "");
                    target.putIfAbsent(key, new ProviderCast(c.getExternalId(), c.getCharacter(), c.getOrder()));
                });
    }

    private void addCrew(List<PersonCrewDto> crew, Map<String, ProviderCrew> target) {
        if (crew == null) return;
        crew.stream()
                .filter(c -> c != null && c.getExternalId() != null)
                .forEach(c -> {
                    String key = c.getExternalId() + "|" + c.getDepartment() + "|" + c.getJob();
                    target.putIfAbsent(key, new ProviderCrew(c.getExternalId(), c.getDepartment(), c.getJob()));
                });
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
                Map.of(DBIso.ISO_EN.getCode(), iso)
        )).collect(Collectors.toUnmodifiableSet());
    }
}
