package com.sitefilm.etl.infrastructure.provider.tmdb.validator;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.dictionaries.LanguageResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.MovieDetailsResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.CreditsResponseDto;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;

@Component
public class TmdbMovieValidator {

    public ValidatedMovie validateResponseAndGet(MovieDetailsResponseDto movie) {
        Long externalId = movie.getExternalId();
        if (externalId == null) {
            throw new ContentValidationException("externalId is null");
        }
        String originalTitle = movie.getOriginalTitle();
        String title = movie.getTitle();
        if ((originalTitle == null || originalTitle.isBlank()) && (title == null || title.isBlank())) {
            throw new ContentValidationException("title is null or title is blank");
        }
        if (originalTitle == null || originalTitle.isBlank()) {
            originalTitle = title;
        }
        if (title == null || title.isBlank()) {
            title = originalTitle;
        }
        Set<LanguageResponseDto> spokenLanguages = movie.getSpokenLanguages();
        CreditsResponseDto persons = Objects.requireNonNullElseGet(movie.getPersons(), CreditsResponseDto::new);
        return new ValidatedMovie(
                externalId,
                title,
                originalTitle,
                movie.getOverview(),
                movie.getStatus(),
                Objects.requireNonNullElseGet(movie.getGenres(), Collections::emptyList),
                movie.getBudget(),
                movie.getReleaseDate(),
                movie.getRevenue(),
                movie.getDuration(),
                Objects.requireNonNullElseGet(movie.getCountries(), Collections::emptySet),
                Objects.requireNonNullElseGet(spokenLanguages, Collections::emptySet),
                movie.getMovieTranslations(),
                persons,
                movie.getPosterPath(),
                movie.getReleaseDates(),
                movie.getOriginalLanguage()
        );
    }
}