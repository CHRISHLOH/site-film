package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

class AnilistResponseDeserializationTest {

    @Test
    void deserializesLeanPageResponse() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();

        AniListResponse response;
        try (InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("anilist/page-response.json")) {
            assertThat(inputStream).isNotNull();
            response = objectMapper.readValue(inputStream, AniListResponse.class);
        }

        assertThat(response.errors()).isNull();

        Page page = response.data().page();
        assertThat(page.pageInfo().hasNextPage()).isTrue();
        assertThat(page.pageInfo().currentPage()).isEqualTo(1);
        assertThat(page.pageInfo().lastPage()).isEqualTo(20);
        assertThat(page.pageInfo().perPage()).isEqualTo(50);
        assertThat(page.pageInfo().total()).isEqualTo(1000);

        assertThat(page.media()).hasSize(1);
        Media media = page.media().getFirst();

        assertThat(media.id()).isEqualTo(101L);
        assertThat(media.idMal()).isEqualTo(5114L);
        assertThat(media.title().romaji()).isEqualTo("Hagane no Renkinjutsushi");
        assertThat(media.title().english()).isEqualTo("Fullmetal Alchemist");
        assertThat(media.title().nativeName()).isEqualTo("鋼の錬金術師");
        assertThat(media.description()).isEqualTo("Two brothers search for the Philosopher's Stone.");
        assertThat(media.format()).isEqualTo("TV");
        assertThat(media.status()).isEqualTo("FINISHED");
        assertThat(media.episodes()).isEqualTo(64);
        assertThat(media.duration()).isEqualTo(24);
        assertThat(media.startDate().year()).isEqualTo(2009);
        assertThat(media.startDate().month()).isEqualTo(4);
        assertThat(media.startDate().day()).isEqualTo(5);
        assertThat(media.endDate().year()).isEqualTo(2010);
        assertThat(media.endDate().month()).isEqualTo(7);
        assertThat(media.endDate().day()).isEqualTo(4);
        assertThat(media.season()).isEqualTo("SPRING");
        assertThat(media.seasonYear()).isEqualTo(2009);
        assertThat(media.countryOfOrigin()).isEqualTo("JP");
        assertThat(media.source()).isEqualTo("MANGA");
        assertThat(media.isAdult()).isFalse();
        assertThat(media.genres()).containsExactly("Action", "Adventure");
        assertThat(media.synonyms()).containsExactly("FMA:B");
        assertThat(media.coverImage().extraLarge()).isEqualTo("https://img.example/anilist/cover-xl.jpg");
        assertThat(media.coverImage().large()).isEqualTo("https://img.example/anilist/cover-l.jpg");
        assertThat(media.coverImage().medium()).isEqualTo("https://img.example/anilist/cover-m.jpg");
        assertThat(media.coverImage().color()).isEqualTo("#112233");

        assertThat(media.tags()).hasSize(1);
        Tag tag = media.tags().getFirst();
        assertThat(tag.id()).isEqualTo(1L);
        assertThat(tag.name()).isEqualTo("Shounen");
        assertThat(tag.rank()).isEqualTo(90);
        assertThat(tag.isMediaSpoiler()).isFalse();

        assertThat(media.characters().pageInfo().hasNextPage()).isTrue();
        assertThat(media.characters().edges()).hasSize(1);
        CharacterEdge characterEdge = media.characters().edges().getFirst();
        assertThat(characterEdge.role()).isEqualTo("MAIN");
        assertThat(characterEdge.node().id()).isEqualTo(11L);
        assertThat(characterEdge.node().name().full()).isEqualTo("Edward Elric");
        assertThat(characterEdge.node().name().nativeName()).isEqualTo("エドワード・エルリック");
        assertThat(characterEdge.node().image().large()).isEqualTo("https://img.example/anilist/character-11.jpg");
        assertThat(characterEdge.voiceActors()).hasSize(1);
        VoiceActor voiceActor = characterEdge.voiceActors().getFirst();
        assertThat(voiceActor.id()).isEqualTo(21L);
        assertThat(voiceActor.name().full()).isEqualTo("Romi Park");
        assertThat(voiceActor.name().nativeName()).isEqualTo("朴璐美");
        assertThat(voiceActor.image().large()).isEqualTo("https://img.example/anilist/voice-21.jpg");

        assertThat(media.staff().pageInfo().hasNextPage()).isFalse();
        assertThat(media.staff().edges()).hasSize(1);
        StaffEdge staffEdge = media.staff().edges().getFirst();
        assertThat(staffEdge.role()).isEqualTo("Director");
        assertThat(staffEdge.node().id()).isEqualTo(31L);
        assertThat(staffEdge.node().name().full()).isEqualTo("Yasuhiro Irie");
        assertThat(staffEdge.node().name().nativeName()).isEqualTo("入江泰浩");
        assertThat(staffEdge.node().image().large()).isEqualTo("https://img.example/anilist/staff-31.jpg");

        assertThat(media.relations().edges()).hasSize(1);
        RelationEdge relationEdge = media.relations().edges().getFirst();
        assertThat(relationEdge.relationType()).isEqualTo("SEQUEL");
        assertThat(relationEdge.node().id()).isEqualTo(102L);
        assertThat(relationEdge.node().type()).isEqualTo("ANIME");
        assertThat(relationEdge.node().format()).isEqualTo("MOVIE");
        assertThat(relationEdge.node().title().romaji())
                .isEqualTo("Fullmetal Alchemist: The Sacred Star of Milos");
    }
}
