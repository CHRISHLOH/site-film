package com.sitefilm.etl.application.mapper.anilist;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.enums.ContentRoleType;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.model.failed.Stage;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.person.Gender;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.port.repository.AnilistDictionaryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Character;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.CharacterEdge;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.CharacterImage;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.CharacterName;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Characters;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Media;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Staff;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.StaffEdge;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.StaffMember;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.VoiceActor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AniListPersonMapperTest {

    private static final Career ACTORS_CAREER =
            new Career((short) 4, CareerType.ACTORS, Map.of("en-US", "Actor"));
    private static final Career DIRECTOR_CAREER =
            new Career((short) 6, CareerType.DIRECTING, Map.of("en-US", "Director"));
    private static final Career KEY_ANIMATION_CAREER =
            new Career((short) 1, CareerType.ART, Map.of("en-US", "Key Animation"));
    private static final Language JAPANESE = new Language((short) 7, "ja", Map.of());

    @Mock
    private AnilistDictionaryPort anilistDictionaryPort;

    @Mock
    private DictionaryRegistry dictionaryRegistry;

    @Mock
    private FailedRecordFactory failedRecordFactory;

    @Mock
    private FailedRecordsRepository failedRecordsRepository;

    private AniListPersonMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new AniListPersonMapper(
                anilistDictionaryPort,
                dictionaryRegistry,
                failedRecordFactory,
                failedRecordsRepository);
    }

    @Test
    void staffWithKnownRoleMapsPersonAndCrewRole() {
        when(anilistDictionaryPort.careerByRole("Director")).thenReturn(DIRECTOR_CAREER);

        AnilistMappedPersons mapped = mapper.map(media(
                new Staff(null, new ArrayList<>(List.of(new StaffEdge(
                        "Director",
                        new StaffMember(10L,
                                new CharacterName("Hayao Miyazaki", "宮崎 駿"),
                                new CharacterImage("miyazaki.jpg")))))),
                null));

        assertThat(mapped.persons()).hasSize(1);
        Person person = mapped.persons().getFirst();
        assertThat(person.getExternalId()).isEqualTo(10L);
        assertThat(person.getName()).isEqualTo("Hayao Miyazaki");
        assertThat(person.getPhotoUrl()).isEqualTo("miyazaki.jpg");
        assertThat(person.getKnownAs()).isEqualTo(CareerType.DIRECTING);
        assertThat(person.getGender()).isEqualTo(Gender.UNKNOWN);
        assertThat(person.getSource()).isEqualTo(Source.ANILIST);
        assertThat(person.getBirthDate()).isNull();
        assertThat(person.getDeathDate()).isNull();
        assertThat(person.getBirthPlace()).isNull();
        assertThat(person.getPersonTranslation()).isEmpty();

        assertThat(mapped.roles()).containsExactly(new AnilistPersonRole(
                10L,
                (short) 6,
                null,
                null,
                ContentRoleType.CREW,
                (short) 1));
        verifyNoInteractions(failedRecordsRepository);
    }

    @Test
    void staffRoleWithParenthesesIsNormalizedBeforeResolving() {
        when(anilistDictionaryPort.careerByRole("Key Animation")).thenReturn(KEY_ANIMATION_CAREER);

        AnilistMappedPersons mapped = mapper.map(media(
                new Staff(null, new ArrayList<>(List.of(new StaffEdge(
                        "Key Animation (eps 1, 5)",
                        new StaffMember(11L,
                                new CharacterName("Animator", null),
                                new CharacterImage("anim.jpg")))))),
                null));

        verify(anilistDictionaryPort).careerByRole("Key Animation");
        assertThat(mapped.persons()).hasSize(1);
        assertThat(mapped.persons().getFirst().getKnownAs()).isEqualTo(CareerType.ART);
        assertThat(mapped.roles()).containsExactly(new AnilistPersonRole(
                11L,
                (short) 1,
                null,
                null,
                ContentRoleType.CREW,
                (short) 1));
    }

    @Test
    void unknownStaffRoleWritesFailedRecordSkipsRoleAndKeepsPerson() {
        when(anilistDictionaryPort.careerByRole("Mystery Job")).thenReturn(null);
        FailedRecord record = new FailedRecord(
                null,
                EntityType.RELATIONSHIP,
                12L,
                Stage.DICTIONARY,
                "UnknownDictionaryKey",
                "missing",
                "{}",
                null);
        when(failedRecordFactory.getUnknownDictionaryKeyFailedRecord(
                EntityType.RELATIONSHIP, 12L, DictionaryType.CAREER, "Mystery Job"))
                .thenReturn(record);

        AnilistMappedPersons mapped = mapper.map(media(
                new Staff(null, new ArrayList<>(List.of(new StaffEdge(
                        "Mystery Job",
                        new StaffMember(12L,
                                new CharacterName(null, "Японское имя"),
                                new CharacterImage(null)))))),
                null));

        assertThat(mapped.persons()).hasSize(1);
        Person person = mapped.persons().getFirst();
        assertThat(person.getName()).isEqualTo("Японское имя");
        assertThat(person.getKnownAs()).isEqualTo(CareerType.UNKNOWN);
        assertThat(person.getPhotoUrl()).isNull();
        assertThat(mapped.roles()).isEmpty();
        verify(failedRecordsRepository).saveFailedRecord(record);
    }

    @Test
    void voiceActorMapsPersonAndCastRoleWithCharacterAndJapaneseLanguage() {
        when(dictionaryRegistry.getCareer(argThat(c ->
                c.getType() == CareerType.ACTORS && "Actor".equals(c.getTranslations().get("en-US")))))
                .thenReturn(ACTORS_CAREER);
        when(dictionaryRegistry.getLanguage(argThat(l -> "ja".equals(l.getIso_639_1()))))
                .thenReturn(JAPANESE);

        AnilistMappedPersons mapped = mapper.map(media(
                null,
                new Characters(null, new ArrayList<>(List.of(new CharacterEdge(
                        "MAIN",
                        new Character(100L,
                                new CharacterName("Naruto Uzumaki", "うずまきナルト"),
                                new CharacterImage("naruto.jpg")),
                        new ArrayList<>(List.of(new VoiceActor(
                                20L,
                                new CharacterName("Junko Takeuchi", "竹内順子"),
                                new CharacterImage("takeuchi.jpg"))))))))));

        assertThat(mapped.persons()).hasSize(1);
        Person person = mapped.persons().getFirst();
        assertThat(person.getExternalId()).isEqualTo(20L);
        assertThat(person.getName()).isEqualTo("Junko Takeuchi");
        assertThat(person.getPhotoUrl()).isEqualTo("takeuchi.jpg");
        assertThat(person.getKnownAs()).isEqualTo(CareerType.ACTORS);
        assertThat(person.getGender()).isEqualTo(Gender.UNKNOWN);
        assertThat(person.getSource()).isEqualTo(Source.ANILIST);
        assertThat(person.getPersonTranslation()).isEmpty();

        assertThat(mapped.roles()).containsExactly(new AnilistPersonRole(
                20L,
                (short) 4,
                "Naruto Uzumaki",
                (short) 7,
                ContentRoleType.CAST,
                (short) 1));
    }

    @Test
    void samePersonInStaffAndVoiceActorsDeduplicatedAndDuplicateRolesCollapsed() {
        when(anilistDictionaryPort.careerByRole("Director")).thenReturn(DIRECTOR_CAREER);
        when(dictionaryRegistry.getCareer(argThat(c ->
                c.getType() == CareerType.ACTORS && "Actor".equals(c.getTranslations().get("en-US")))))
                .thenReturn(ACTORS_CAREER);
        when(dictionaryRegistry.getLanguage(argThat(l -> "ja".equals(l.getIso_639_1()))))
                .thenReturn(JAPANESE);

        Staff staff = new Staff(null, new ArrayList<>(List.of(
                new StaffEdge("Director", new StaffMember(30L,
                        new CharacterName("Same Person", null), new CharacterImage("p.jpg"))),
                new StaffEdge("Director", new StaffMember(30L,
                        new CharacterName("Same Person", null), new CharacterImage("p.jpg"))))));
        Characters characters = new Characters(null, new ArrayList<>(List.of(
                new CharacterEdge("MAIN",
                        new Character(100L, new CharacterName("Hero", null), new CharacterImage(null)),
                        new ArrayList<>(List.of(new VoiceActor(30L,
                                new CharacterName("Same Person", null), new CharacterImage("p.jpg"))))),
                new CharacterEdge("MAIN",
                        new Character(100L, new CharacterName("Hero", null), new CharacterImage(null)),
                        new ArrayList<>(List.of(new VoiceActor(30L,
                                new CharacterName("Same Person", null), new CharacterImage("p.jpg"))))))));

        AnilistMappedPersons mapped = mapper.map(media(staff, characters));

        assertThat(mapped.persons()).hasSize(1);
        assertThat(mapped.persons().getFirst().getExternalId()).isEqualTo(30L);
        assertThat(mapped.roles()).hasSize(2);
        assertThat(mapped.roles()).extracting(AnilistPersonRole::type)
                .containsExactly(ContentRoleType.CREW, ContentRoleType.CAST);
    }

    @Test
    void nullSafeEmptyAndNullRelationsProduceEmptyResult() {
        AnilistMappedPersons empty = mapper.map(media(
                new Staff(null, null),
                new Characters(null, null)));
        assertThat(empty.persons()).isEmpty();
        assertThat(empty.roles()).isEmpty();

        AnilistMappedPersons nullRelations = mapper.map(media(null, null));
        assertThat(nullRelations.persons()).isEmpty();
        assertThat(nullRelations.roles()).isEmpty();

        AnilistMappedPersons emptyActors = mapper.map(media(
                new Staff(null, new ArrayList<>()),
                new Characters(null, new ArrayList<>(List.of(new CharacterEdge(
                        "MAIN",
                        new Character(100L,
                                new CharacterName("Hero", null),
                                new CharacterImage(null)),
                        null))))));
        assertThat(emptyActors.persons()).isEmpty();
        assertThat(emptyActors.roles()).isEmpty();
        verifyNoInteractions(failedRecordFactory, failedRecordsRepository);
    }

    private static Media media(Staff staff, Characters characters) {
        return new Media(
                1L,
                null,
                null,
                null,
                "TV",
                "FINISHED",
                12,
                24,
                null,
                null,
                null,
                null,
                null,
                null,
                false,
                List.of(),
                List.of(),
                null,
                List.of(),
                characters,
                staff,
                null);
    }
}
