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
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.AggregateCastDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.AggregateCreditsDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.AggregateCrewDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.AggregateJobDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.AggregateRoleDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.validator.ValidatedSeries;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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
        CreditsImported credits = mapAggregateCredits(series.aggregateCredits());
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
                Collections.emptySet(),
                credits
        );
    }

    private SeriesDetails mapSeriesDetails(ValidatedSeries series) {
        List<Season> seasons = mapSeasons(series.seasons(), series.episodesBySeason(), series.seasonTranslations());
        return new SeriesDetails(
                series.numberOfSeasons(),
                series.numberOfEpisodes(),
                series.firstAirDate(),
                series.lastAirDate(),
                series.inProduction(),
                seasons
        );
    }

    private List<Season> mapSeasons(List<SeasonDto> seasons,
                                    Map<Integer, List<EpisodeDto>> episodesBySeason,
                                    Map<Integer, SeriesTranslations> seasonTranslations) {
        return seasons.stream()
                .map(season -> {
                    Integer seasonNumber = season.getSeasonNumber();
                    List<EpisodeDto> episodeDtos = episodesBySeason == null
                            ? Collections.emptyList()
                            : episodesBySeason.getOrDefault(seasonNumber, Collections.emptyList());
                    List<Episode> episodes = episodeDtos.stream().map(this::mapEpisode).toList();
                    SeriesTranslations translations = seasonTranslations == null ? null : seasonTranslations.get(seasonNumber);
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

    private Episode mapEpisode(EpisodeDto episode) {
        List<EpisodeCredit> credits = new ArrayList<>();
        if (episode.getGuestStars() != null) {
            for (PersonCastDto g : episode.getGuestStars()) {
                credits.add(new EpisodeCredit(
                        g.getExternalId(),
                        g.getCharacter(),
                        g.getOrder(),
                        null,
                        null,
                        true
                ));
            }
        }
        if (episode.getCrew() != null) {
            for (PersonCrewDto c : episode.getCrew()) {
                credits.add(new EpisodeCredit(
                        c.getExternalId(),
                        null,
                        null,
                        c.getDepartment(),
                        c.getJob(),
                        false
                ));
            }
        }
        return new Episode(
                episode.getExternalId(),
                episode.getEpisodeNumber(),
                episode.getSeasonNumber(),
                episode.getName(),
                episode.getOverview(),
                episode.getAirDate(),
                episode.getRuntime(),
                episode.getEpisodeType(),
                credits
        );
    }

    private CreditsImported mapAggregateCredits(AggregateCreditsDto aggregateCredits) {
        if (aggregateCredits == null) {
            return new CreditsImported(Collections.emptyList(), Collections.emptyList());
        }
        List<Cast> cast = mapAggregateCast(aggregateCredits.getCast());
        List<Crew> crew = mapAggregateCrew(aggregateCredits.getCrew());
        return new CreditsImported(cast, crew);
    }

    private List<Cast> mapAggregateCast(List<AggregateCastDto> cast) {
        if (cast == null || cast.isEmpty()) {
            return Collections.emptyList();
        }
        List<Cast> result = new ArrayList<>();
        for (AggregateCastDto c : cast) {
            if (c == null || c.getId() == null || c.getRoles() == null || c.getRoles().isEmpty()) {
                continue;
            }
            AggregateRoleDto role = c.getRoles().get(0);
            String character = role != null ? role.getCharacter() : null;
            result.add(new Cast(c.getId(), character, (short) result.size()));
        }
        return result;
    }

    private List<Crew> mapAggregateCrew(List<AggregateCrewDto> crew) {
        if (crew == null || crew.isEmpty()) {
            return Collections.emptyList();
        }
        List<Crew> result = new ArrayList<>();
        for (AggregateCrewDto c : crew) {
            if (c == null || c.getId() == null || c.getJobs() == null || c.getJobs().isEmpty()) {
                continue;
            }
            for (AggregateJobDto job : c.getJobs()) {
                if (job == null) continue;
                result.add(new Crew(c.getId(), job.getDepartment(), job.getJob()));
            }
        }
        return result;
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
}