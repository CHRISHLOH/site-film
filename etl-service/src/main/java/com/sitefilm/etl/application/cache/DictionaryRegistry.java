package com.sitefilm.etl.application.cache;

import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.dictionaries.CareerKey;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.DictionariesData;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.locale.DBIso;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Кэш канонических справочников, загружается один раз на старте из БД
 * (справочники + dictionary_external_mappings). Ничего не создаёт:
 * неизвестный ключ — пустой результат/null, вызывающий код пишет failed-record.
 */
@Component
public class DictionaryRegistry {

    private volatile Map<Integer, List<Genre>> genres = Map.of();
    private volatile Map<String, Country> countries = Map.of();
    private volatile Map<CareerKey, Career> careers = Map.of();
    private volatile Map<String, Language> languages = Map.of();

    public void register(DictionariesData data) {
        genres = data.genres().stream()
                .collect(Collectors.groupingBy(Genre::getExternalId));
        countries = data.countries().stream()
                .collect(Collectors.toMap(Country::getIso_3166_1, c -> c, (a, _) -> a));
        careers = data.careers().stream()
                .collect(Collectors.toMap(DictionaryRegistry::careerKey, c -> c, (a, _) -> a));
        languages = data.languages().stream()
                .collect(Collectors.toMap(Language::getIso_639_1, l -> l, (a, _) -> a));
    }

    public List<Genre> getGenre(Genre genre) {
        return genres.getOrDefault(genre.getExternalId(), List.of());
    }

    public Country getCountry(Country country) {
        return countries.get(country.getIso_3166_1());
    }

    public Career getCareer(Career career) {
        return careers.get(careerKey(career));
    }

    public Language getLanguage(Language language) {
        return languages.get(language.getIso_639_1());
    }

    private static CareerKey careerKey(Career career) {
        return new CareerKey(career.getType(), career.getTranslations().get(DBIso.ISO_EN.getCode()));
    }
}
