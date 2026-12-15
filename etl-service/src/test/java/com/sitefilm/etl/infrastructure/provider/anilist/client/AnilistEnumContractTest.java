package com.sitefilm.etl.infrastructure.provider.anilist.client;

import com.sitefilm.etl.infrastructure.provider.anilist.client.request.AnilistRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Контрактный тест: значения enum'ов AniList, на которые ссылаются наши маппинги,
 * должны присутствовать в ответе introspection AniList.
 */
class AnilistEnumContractTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    // Миграция 018 (seed-media-format-mappings): entity_type = 8 (MEDIA_FORMAT), source = 2 (ANILIST)
    private static final Set<String> MAPPED_MEDIA_FORMATS = Set.of(
            "TV",
            "TV_SHORT",
            "MOVIE",
            "SPECIAL",
            "OVA",
            "ONA",
            "MUSIC"
    );

    // Миграция 006 (seed-content-status-mappings): entity_type = 7 (CONTENT_STATUS), source = 2 (ANILIST)
    private static final Set<String> MAPPED_MEDIA_STATUSES = Set.of(
            "FINISHED",
            "RELEASING",
            "NOT_YET_RELEASED",
            "CANCELLED",
            "HIATUS"
    );

    // Миграция 019 (anime_details.release_season): 1 = WINTER, 2 = SPRING, 3 = SUMMER, 4 = FALL
    private static final Set<String> MAPPED_MEDIA_SEASONS = Set.of(
            "WINTER",
            "SPRING",
            "SUMMER",
            "FALL"
    );

    // Миграция 020 (seed-anilist-source-mappings): entity_type = 6 (TAG), source = 2 (ANILIST)
    private static final Set<String> MAPPED_MEDIA_SOURCE_KEYS = Set.of(
            "SOURCE:ORIGINAL",
            "SOURCE:MANGA",
            "SOURCE:LIGHT_NOVEL",
            "SOURCE:VISUAL_NOVEL",
            "SOURCE:VIDEO_GAME",
            "SOURCE:NOVEL",
            "SOURCE:WEB_NOVEL",
            "SOURCE:DOUJINSHI",
            "SOURCE:COMIC",
            "SOURCE:LIVE_ACTION",
            "SOURCE:GAME",
            "SOURCE:PICTURE_BOOK",
            "SOURCE:MULTIMEDIA_PROJECT"
    );

    // ANIME и OTHER по решению T5a остаются без SOURCE-тега
    private static final Set<String> UNMAPPED_MEDIA_SOURCES = Set.of(
            "ANIME",
            "OTHER"
    );

    private static final String SOURCE_KEY_PREFIX = "SOURCE:";

    // Миграция 019 (seed-relation-type-mappings): entity_type = 9 (RELATION_TYPE), source = 2 (ANILIST)
    private static final Set<String> MAPPED_MEDIA_RELATIONS = Set.of(
            "PREQUEL",
            "SEQUEL",
            "PARENT",
            "SIDE_STORY",
            "SPIN_OFF",
            "ADAPTATION",
            "SOURCE",
            "ALTERNATIVE",
            "CHARACTER",
            "SUMMARY",
            "COMPILATION",
            "OTHER",
            "CONTAINS"
    );

    private JsonNode introspection;

    @BeforeEach
    void loadFixture() throws Exception {
        try (InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("anilist/introspection.json")) {
            assertThat(inputStream).as("фикстура anilist/introspection.json").isNotNull();
            introspection = OBJECT_MAPPER.readTree(inputStream);
        }
    }

    @Test
    void mediaFormatsCoveredByMappings() {
        assertCovered("mediaFormats", MAPPED_MEDIA_FORMATS);
    }

    @Test
    void mediaStatusesCoveredByMappings() {
        assertCovered("mediaStatuses", MAPPED_MEDIA_STATUSES);
    }

    @Test
    void mediaSeasonsCoveredByMappings() {
        assertCovered("mediaSeasons", MAPPED_MEDIA_SEASONS);
        assertThat(enumValues("mediaSeasons"))
                .as("AniList MediaSeason должен совпадать с 4 каноническими сезонами")
                .containsExactlyInAnyOrderElementsOf(MAPPED_MEDIA_SEASONS);
    }

    @Test
    void mediaSourcesCoveredByMappings() {
        Set<String> apiValues = enumValues("mediaSources");

        assertThat(apiValues)
                .as("AniList MediaSource: все 15 значений из контракта")
                .hasSize(15)
                .containsAll(MAPPED_MEDIA_SOURCE_KEYS.stream()
                        .map(key -> key.substring(SOURCE_KEY_PREFIX.length()))
                        .toList())
                .containsAll(UNMAPPED_MEDIA_SOURCES);

        Set<String> mappedValues = new TreeSet<>();
        for (String key : MAPPED_MEDIA_SOURCE_KEYS) {
            mappedValues.add(key.substring(SOURCE_KEY_PREFIX.length()));
        }
        assertThat(mappedValues)
                .as("миграция 020 покрывает 13 из 15 значений MediaSource")
                .hasSize(13)
                .doesNotContainAnyElementsOf(UNMAPPED_MEDIA_SOURCES);

        assertCovered("mediaSources", mappedValues);
    }

    @Test
    void mediaRelationsCoveredByMappings() {
        assertCovered("mediaRelations", MAPPED_MEDIA_RELATIONS);
    }

    @Test
    void buildIntrospectionQuery_containsSixTypeRequests() {
        String query = AnilistRequest.buildIntrospectionQuery();

        assertThat(query).contains("__type(name: \"MediaType\")");
        assertThat(query).contains("__type(name: \"MediaFormat\")");
        assertThat(query).contains("__type(name: \"MediaStatus\")");
        assertThat(query).contains("__type(name: \"MediaSeason\")");
        assertThat(query).contains("__type(name: \"MediaSource\")");
        assertThat(query).contains("__type(name: \"MediaRelation\")");

        int typeRequests = countOccurrences(query, "__type(");
        assertThat(typeRequests)
                .as("introspection-запрос должен содержать 6 __type-запросов")
                .isEqualTo(6);
    }

    private void assertCovered(String apiTypeName, Set<String> mappedValues) {
        Set<String> apiValues = enumValues(apiTypeName);

        Set<String> missing = new TreeSet<>(mappedValues);
        missing.removeAll(apiValues);

        assertThat(missing)
                .as("%s: маппинги ссылаются на значения, отсутствующие в AniList", apiTypeName)
                .isEmpty();
    }

    private Set<String> enumValues(String apiTypeName) {
        JsonNode typeNode = introspection.path("data").path(apiTypeName);
        assertThat(typeNode.isMissingNode())
                .as("%s: тип отсутствует в фикстуре introspection", apiTypeName)
                .isFalse();

        JsonNode enumValues = typeNode.path("enumValues");
        assertThat(enumValues.isArray())
                .as("%s.enumValues: ожидался массив", apiTypeName)
                .isTrue();

        Set<String> values = new LinkedHashSet<>();
        for (JsonNode enumValue : enumValues) {
            values.add(enumValue.path("name").asString());
        }
        return values;
    }

    private static int countOccurrences(String text, String token) {
        int count = 0;
        int index = text.indexOf(token);
        while (index >= 0) {
            count++;
            index = text.indexOf(token, index + token.length());
        }
        return count;
    }
}
