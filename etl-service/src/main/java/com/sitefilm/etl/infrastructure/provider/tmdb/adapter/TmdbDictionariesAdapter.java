package com.sitefilm.etl.infrastructure.provider.tmdb.adapter;

import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.provider.ProviderCareer;
import com.sitefilm.etl.domain.model.provider.ProviderCountry;
import com.sitefilm.etl.domain.model.provider.ProviderGenre;
import com.sitefilm.etl.domain.model.provider.ProviderLanguage;
import com.sitefilm.etl.domain.port.api.DictionariesProviderPort;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.dictionaries.CareerResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.dictionaries.CountryResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.dictionaries.GenreResponseDto;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.infrastructure.provider.tmdb.client.DictionariesTmdbClient;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.dictionaries.LanguageResponseDto;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Stream;

@Component
public class TmdbDictionariesAdapter implements DictionariesProviderPort {
    private final DictionariesTmdbClient dictionariesTmdbClient;
    private static final Set<String> LOCALES = LocaleRegistry.getDBLocales();
    private static final Set<String> LANGUAGES = LocaleRegistry.getIso6391();

    public TmdbDictionariesAdapter(DictionariesTmdbClient dictionariesTmdbClient) {
        this.dictionariesTmdbClient = dictionariesTmdbClient;
    }

    @Override
    public List<ProviderGenre> fetchGenres() {
        return Stream.of(
                        LANGUAGES.stream().map(
                                locale -> {
                                    GenreResponseDto response = dictionariesTmdbClient.getGenreMovies(locale);
                                    response.getGenres().forEach(genre -> genre.setLanguage(locale));
                                    return response;
                                }
                        ),
                        LANGUAGES.stream().map(
                                locale -> {
                                    GenreResponseDto response = dictionariesTmdbClient.getGenreSeries(locale);
                                    response.getGenres().forEach(genre -> genre.setLanguage(locale));
                                    return response;
                                }
                        )
                )
                .flatMap(s -> s)
                .flatMap(r -> r.getGenres().stream())
                .map(genreDto -> new ProviderGenre(
                        genreDto.getExternal_id(),
                        genreDto.getName(),
                        genreDto.getLanguage()
                ))
                .toList();
    }

    @Override
    public List<ProviderCareer> fetchCareers() {
        List<CareerResponseDto> careerResponseDtoList = dictionariesTmdbClient.getCareers();
        Set<String> seen = new HashSet<>();
        Set<ProviderCareer> result = new HashSet<>();
        for (CareerResponseDto dto : careerResponseDtoList) {
            if (dto == null || dto.getDepartment() == null || dto.getJobs() == null) {
                continue;
            }
            CareerType type = CareerType.fromTmdb(dto.getDepartment());
            for (String job : dto.getJobs()) {
                if (job == null || job.isBlank()) continue;
                String key = type.getId() + "|" + job;
                if (seen.add(key)) {
                    Map<String, String> translations = new HashMap<>();
                    translations.put(DBIso.ISO_EN.getCode(), job);
                    ProviderCareer career = new ProviderCareer(
                            type,
                            translations
                    );
                    result.add(career);
                }
            }
        }
        return result.stream().toList();
    }

    @Override
    public List<ProviderCountry> fetchCountries() {
        List<List<CountryResponseDto>> tmdbList = LOCALES.stream().map(locales -> {
            List<CountryResponseDto> countryResponseDtoList = dictionariesTmdbClient.getCountries(locales);
            countryResponseDtoList.forEach(countryResponseDto -> countryResponseDto.setLocale(locales));
            return countryResponseDtoList;
        }).toList();

        Map<String, ProviderCountry> finalMap= new HashMap<>();

        for(List<CountryResponseDto> countryResponseDtoList : tmdbList) {
            for(CountryResponseDto countryResponseDto : countryResponseDtoList) {
                finalMap.computeIfAbsent(countryResponseDto.getIso_3166_1(),
                        code -> new ProviderCountry(
                                code,
                                new HashMap<>()
                        )
                ).translations().put(countryResponseDto.getLocale(), countryResponseDto.getNativeName());
            }
        }
        return new ArrayList<>(finalMap.values());
    }

    @Override
    public List<ProviderLanguage> fetchLanguages() {
        List<LanguageResponseDto> languageResponseDtoList = dictionariesTmdbClient.getLanguages();
        return languageResponseDtoList.stream()
                .map(dto ->
                        new ProviderLanguage(
                                dto.getIso_639_1(),
                                dto.getEnglishName(),
                                dto.getName()))
                .toList();
    }
}
