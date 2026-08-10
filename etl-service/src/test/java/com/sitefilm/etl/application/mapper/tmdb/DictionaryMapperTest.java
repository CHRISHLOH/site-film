package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.provider.ProviderCareer;
import com.sitefilm.etl.domain.model.provider.ProviderCountry;
import com.sitefilm.etl.domain.model.provider.ProviderGenre;
import com.sitefilm.etl.domain.model.provider.ProviderLanguage;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DictionaryMapperTest {

    private DictionaryMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new DictionaryMapper(new LocaleRegistry());
    }

    @Test
    void genreMapping_mergesByExternalId() {
        List<ProviderGenre> input = List.of(
                new ProviderGenre(18, "Drama", "en"),
                new ProviderGenre(18, "Драма", "ru"),
                new ProviderGenre(35, "Comedy", "en")
        );

        List<Genre> result = mapper.genreMapping(input);

        assertThat(result).hasSize(2);
        Genre drama = result.stream().filter(g -> g.getExternalId() == 18).findFirst().orElseThrow();
        assertThat(drama.getTranslations()).containsKeys("en-US", "ru-RU");
        assertThat(drama.getTranslations().get("en-US")).isEqualTo("Drama");
        assertThat(drama.getTranslations().get("ru-RU")).isEqualTo("Драма");
    }

    @Test
    void genreMapping_nullId() {
        List<ProviderGenre> input = List.of(
                new ProviderGenre(18, "Drama", "en")
        );

        List<Genre> result = mapper.genreMapping(input);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isNull();
        assertThat(result.getFirst().getExternalId()).isEqualTo(18);
    }

    @Test
    void careerMapping_mapsAllFields() {
        List<ProviderCareer> input = List.of(
                new ProviderCareer(CareerType.DIRECTING, Map.of(DBIso.ISO_EN.getCode(), "Director"))
        );

        List<Career> result = mapper.careerMapping(input);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getType()).isEqualTo(CareerType.DIRECTING);
        assertThat(result.getFirst().getTranslations().get(DBIso.ISO_EN.getCode())).isEqualTo("Director");
    }

    @Test
    void careerMapping_enforcesEnUsTranslation() {
        List<ProviderCareer> input = List.of(
                new ProviderCareer(CareerType.ACTORS, Map.of("ru-RU", "Актёр"))
        );

        assertThatThrownBy(() -> mapper.careerMapping(input))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("en-US");
    }

    @Test
    void countryMapping_mapsIsoAndTranslations() {
        List<ProviderCountry> input = List.of(
                new ProviderCountry("US", Map.of("en-US", "United States", "ru-RU", "США"))
        );

        List<Country> result = mapper.countryMapping(input);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getIso_3166_1()).isEqualTo("US");
        assertThat(result.getFirst().getTranslations()).hasSize(2);
    }

    @Test
    void languageMapping_mapsIsoAndEnglishName() {
        List<ProviderLanguage> input = List.of(
                new ProviderLanguage("en", "English", "English")
        );

        List<Language> result = mapper.languageMapping(input);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getIso_639_1()).isEqualTo("en");
        assertThat(result.getFirst().getTranslations().get(DBIso.ISO_EN.getCode())).isEqualTo("English");
    }

    @Test
    void languageMapping_multipleLanguages() {
        List<ProviderLanguage> input = List.of(
                new ProviderLanguage("en", "English", "English"),
                new ProviderLanguage("ru", "Russian", "Русский")
        );

        List<Language> result = mapper.languageMapping(input);

        assertThat(result).hasSize(2);
    }
}
