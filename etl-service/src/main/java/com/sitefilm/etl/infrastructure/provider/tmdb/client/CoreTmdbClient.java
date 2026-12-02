package com.sitefilm.etl.infrastructure.provider.tmdb.client;

import com.sitefilm.etl.configuration.TmdbUrlProperties;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.CountPageResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonDetailsResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.TmdbMoviePageResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.MovieDetailsResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeriesDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.TmdbSeriesPageResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClient;

@Slf4j
public class CoreTmdbClient {
    private final RestClient restClient;
    private final TmdbUrlProperties urlProperties;

    public CoreTmdbClient(RestClient restClient, TmdbUrlProperties urlProperties) {
        this.restClient = restClient;
        this.urlProperties = urlProperties;
    }

    public TmdbMoviePageResponse loadMovieIds(Integer page) {
        log.info("Запрос id фильмов, page={}", page);
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(urlProperties.getMoviePage())
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(TmdbMoviePageResponse.class);
    }

    public MovieDetailsResponseDto loadMovieDetails(Long movieId) {
        log.info("Запрос на данные из фильма с id={}", movieId);
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(urlProperties.getMoviesDetails())
                        .queryParam("append_to_response", "translations,credits,release_dates")
                        .build(movieId))
                .retrieve()
                .body(MovieDetailsResponseDto.class);
    }

    public PersonDetailsResponseDto loadPersonDetails(Long personId) {
        return restClient.get()
                .uri(uriBuilder ->
                        uriBuilder
                                .path(urlProperties.getPersonDetails())
                                .queryParam("append_to_response", "translations")
                                .build(personId))
                .retrieve()
                .body(PersonDetailsResponseDto.class);
    }

    public CountPageResponse loadTopRatedMovieCountPage() {
        log.info("Запрос на кол-во страниц фильмов");
        return restClient.get()
                .uri(uriBuilder ->
                        uriBuilder.path(urlProperties.getMoviePage())
                                .build())
                .retrieve()
                .body(CountPageResponse.class);
    }

    public SeriesDetailsResponse loadSeriesDetails(Long seriesId) {
        log.info("Запрос на данные сериала с id={}", seriesId);
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(urlProperties.getSeriesDetails())
                        .queryParam("append_to_response", "translations,credits,content_ratings")
                        .build(seriesId))
                .retrieve()
                .body(SeriesDetailsResponse.class);
    }

    public SeasonDetailsResponse loadSeasonDetails(Long seriesId, Integer seasonNumber) {
        log.info("Запрос на данные сезона {} сериала с id={}", seasonNumber, seriesId);
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(urlProperties.getSeasonDetails())
                        .queryParam("append_to_response", "translations,credits")
                        .build(seriesId, seasonNumber))
                .retrieve()
                .body(SeasonDetailsResponse.class);
    }

    public EpisodeDetailsResponse loadEpisodeDetails(Long seriesId, Integer seasonNumber, Integer episodeNumber) {
        log.info("Запрос на данные эпизода S{}E{} сериала с id={}", seasonNumber, episodeNumber, seriesId);
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(urlProperties.getEpisodeDetails())
                        .queryParam("append_to_response", "translations,credits")
                        .build(seriesId, seasonNumber, episodeNumber))
                .retrieve()
                .body(EpisodeDetailsResponse.class);
    }

    public TmdbSeriesPageResponse loadTopRatedSeriesPage(Integer page) {
        log.info("Запрос id сериалов, page={}", page);
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(urlProperties.getSeriesPage())
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(TmdbSeriesPageResponse.class);

    }

    public CountPageResponse loadTopRatedSeriesCountPage() {
        log.info("Запрос на кол-во страниц сериалов");
        return restClient.get()
                .uri(uriBuilder ->
                        uriBuilder.path(urlProperties.getSeriesPage())
                                .build())
                .retrieve()
                .body(CountPageResponse.class);
    }
}
