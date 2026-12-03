package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawContentData;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.*;
import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.GenreDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.RelationshipsCountryDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.dictionaries.LanguageResponseDto;
import com.sitefilm.etl.domain.model.content.enums.AgeRating;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.port.repository.ContentStatusRepositoryPort;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.ReleaseDatesResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCastDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCrewDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.ValidatedMovie;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TmdbMovieMapper {
    private static final ContentType CONTENT_TYPE = ContentType.MOVIE;
    private static final Source SOURCE = Source.TMDB;
    private final ContentTranslationMovieMapper translationMovieMapper;
    private final ContentStatusRepositoryPort contentStatusRepository;
    private final TmdbAgeRatingResolver ageRatingResolver;

    public TmdbMovieMapper(ContentTranslationMovieMapper translationMovieMapper,
                           ContentStatusRepositoryPort contentStatusRepository,
                           TmdbAgeRatingResolver ageRatingResolver) {
        this.translationMovieMapper = translationMovieMapper;
        this.contentStatusRepository = contentStatusRepository;
        this.ageRatingResolver = ageRatingResolver;
    }

    public RawContentData fetchDetails(ValidatedMovie movie) {
        List<DataContentTranslation> translations = translationMovieMapper.aggregate(
                movie.movieTranslations() == null ? Collections.emptyList()
                        : Objects.requireNonNullElseGet(movie.movieTranslations().getMovieTranslations(), Collections::emptyList),
                movie.title(), movie.overview());
        MovieDetails movieDetails = mapMovieDetails(movie);
        List<Genre> genres = genresReferenceMapping(movie.genres());
        Set<Country> countries = countriesReferenceMapping(movie.countries());
        Set<Language> spokenLanguages = languagesReferenceMapping(movie.spokenLanguages());
        List<ProviderCast> cast = mapCast(movie.persons() == null ? null : movie.persons().getCast());
        List<ProviderCrew> crew = mapCrew(movie.persons() == null ? null : movie.persons().getCrew());
        CreditsImported credits = new CreditsImported(cast, crew);
        return new RawContentData(
                movie.originalTitle(),
                CONTENT_TYPE,
                contentStatusRepository.resolveId(SOURCE, movie.status()),
                movie.externalId(),
                SOURCE,
                resolveAgeRating(movie),
                movie.posterPath(),
                translations,
                movieDetails,
                genres,
                countries,
                spokenLanguages,
                credits,
                movie.originalLanguage()
        );
    }

    private AgeRating resolveAgeRating(ValidatedMovie movie) {
        ReleaseDatesResponse releaseDates = movie.releaseDates();
        if (releaseDates == null || releaseDates.results() == null) {
            return null;
        }
        Map<String, String> certByCountry = new LinkedHashMap<>();
        for (ReleaseDatesResponse.CountryReleaseDates country : releaseDates.results()) {
            if (country.iso31661() == null || country.releaseDates() == null) continue;
            country.releaseDates().stream()
                    .map(ReleaseDatesResponse.ReleaseDateEntry::certification)
                    .filter(cert -> cert != null && !cert.isBlank())
                    .map(String::trim)
                    .findFirst()
                    .ifPresent(cert -> certByCountry.putIfAbsent(country.iso31661(), cert));
        }
        Set<String> productionCountries = movie.countries().stream()
                .map(RelationshipsCountryDto::iso3166_1)
                .collect(Collectors.toSet());
        return ageRatingResolver.resolve(movie.externalId(), certByCountry, productionCountries);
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
                Map.of(DBIso.ISO_EN.getCode(), dto.name()))).collect(Collectors.toUnmodifiableSet());
    }

    private Set<Language> languagesReferenceMapping(Set<LanguageResponseDto> languages) {
        return languages.stream().map(dto -> new Language(
                null,
                dto.getIso_639_1(),
                Map.of(DBIso.ISO_EN.getCode(), dto.getName())
        )).collect(Collectors.toUnmodifiableSet());
    }

    private MovieDetails mapMovieDetails(ValidatedMovie movie) {
        return new MovieDetails(
                movie.budget(),
                movie.revenue(),
                movie.duration(),
                movie.releaseDate());
    }

    private List<ProviderCast> mapCast(List<PersonCastDto> cast) {
        if (cast == null) return Collections.emptyList();
        return cast.stream().map(personDto -> new ProviderCast(
                personDto.getExternalId(),
                personDto.getCharacter(),
                personDto.getOrder()
        )).toList();
    }

    private List<ProviderCrew> mapCrew(List<PersonCrewDto> crew) {
        if (crew == null) return Collections.emptyList();
        return crew.stream().map(personDto -> new ProviderCrew(
                personDto.getExternalId(),
                personDto.getDepartment(),
                personDto.getJob()
        )).toList();
    }
}
