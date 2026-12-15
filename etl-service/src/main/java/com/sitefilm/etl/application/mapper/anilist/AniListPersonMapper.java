package com.sitefilm.etl.application.mapper.anilist;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.enums.ContentRoleType;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.person.Gender;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.port.repository.AnilistDictionaryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.CharacterEdge;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.CharacterImage;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.CharacterName;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Media;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.StaffEdge;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.VoiceActor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Маппинг персон AniList (staff и voiceActors) в доменные Person и роли.
 *
 * <p>Неизвестная должность staff пишется в failed-record и пропускает роль,
 * но сама персона сохраняется с knownAs = UNKNOWN.
 */
@Component
public class AniListPersonMapper {

    private static final Career ACTORS_CAREER =
            new Career(null, CareerType.ACTORS, Map.of(DBIso.ISO_EN.getCode(), "Actor"));
    private static final Language JAPANESE_LANGUAGE =
            new Language(null, "ja", Map.of());

    private static final Pattern PARENTHESIZED_SUFFIX = Pattern.compile("\\([^)]*\\)");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private final AnilistDictionaryPort anilistDictionaryPort;
    private final DictionaryRegistry dictionaryRegistry;
    private final FailedRecordFactory failedRecordFactory;
    private final FailedRecordsRepository failedRecordsRepository;

    public AniListPersonMapper(AnilistDictionaryPort anilistDictionaryPort,
                               DictionaryRegistry dictionaryRegistry,
                               FailedRecordFactory failedRecordFactory,
                               FailedRecordsRepository failedRecordsRepository) {
        this.anilistDictionaryPort = anilistDictionaryPort;
        this.dictionaryRegistry = dictionaryRegistry;
        this.failedRecordFactory = failedRecordFactory;
        this.failedRecordsRepository = failedRecordsRepository;
    }

    public AnilistMappedPersons map(Media media) {
        Map<Long, Person> persons = new LinkedHashMap<>();
        Map<RoleKey, AnilistPersonRole> roles = new LinkedHashMap<>();
        short order = 1;

        if (media != null && media.staff() != null) {
            for (StaffEdge edge : nullSafe(media.staff().edges())) {
                if (edge == null || edge.node() == null || edge.node().id() == null) {
                    continue;
                }
                Long personId = edge.node().id();
                String normalizedRole = normalize(edge.role());
                Career career = hasText(normalizedRole)
                        ? anilistDictionaryPort.careerByRole(normalizedRole)
                        : null;

                persons.putIfAbsent(personId, buildPerson(
                        personId,
                        edge.node().name(),
                        edge.node().image(),
                        career != null ? career.getType() : CareerType.UNKNOWN));

                if (career != null) {
                    AnilistPersonRole role = new AnilistPersonRole(
                            personId,
                            career.getId(),
                            null,
                            null,
                            ContentRoleType.CREW,
                            order);
                    if (roles.putIfAbsent(new RoleKey(personId, career.getId(), null, null), role) == null) {
                        order++;
                    }
                } else if (hasText(normalizedRole)) {
                    saveUnknownCareer(personId, normalizedRole);
                }
            }
        }

        if (media != null && media.characters() != null) {
            Career actorCareer = null;
            boolean actorCareerResolved = false;
            Short japaneseLanguageId = null;
            boolean japaneseLanguageResolved = false;

            for (CharacterEdge characterEdge : nullSafe(media.characters().edges())) {
                if (characterEdge == null || characterEdge.node() == null) {
                    continue;
                }
                String characterName = characterName(characterEdge.node().name());
                for (VoiceActor voiceActor : nullSafe(characterEdge.voiceActors())) {
                    if (voiceActor == null || voiceActor.id() == null) {
                        continue;
                    }
                    if (!actorCareerResolved) {
                        actorCareer = dictionaryRegistry.getCareer(ACTORS_CAREER);
                        actorCareerResolved = true;
                    }
                    if (actorCareer == null) {
                        saveUnknownCareer(voiceActor.id(), ACTORS_CAREER.getTranslations()
                                .get(DBIso.ISO_EN.getCode()));
                        continue;
                    }
                    if (!japaneseLanguageResolved) {
                        Language japanese = dictionaryRegistry.getLanguage(JAPANESE_LANGUAGE);
                        japaneseLanguageId = japanese == null ? null : japanese.getId();
                        japaneseLanguageResolved = true;
                    }

                    Long personId = voiceActor.id();
                    persons.putIfAbsent(personId, buildPerson(
                            personId,
                            voiceActor.name(),
                            voiceActor.image(),
                            CareerType.ACTORS));

                    AnilistPersonRole role = new AnilistPersonRole(
                            personId,
                            actorCareer.getId(),
                            characterName,
                            japaneseLanguageId,
                            ContentRoleType.CAST,
                            order);
                    if (roles.putIfAbsent(
                            new RoleKey(personId, actorCareer.getId(), characterName, japaneseLanguageId), role) == null) {
                        order++;
                    }
                }
            }
        }

        return new AnilistMappedPersons(new ArrayList<>(persons.values()), new ArrayList<>(roles.values()));
    }

    private static Person buildPerson(Long externalId,
                                      CharacterName name,
                                      CharacterImage image,
                                      CareerType knownAs) {
        return Person.builder()
                .name(resolveName(name))
                .birthDate(null)
                .deathDate(null)
                .gender(Gender.UNKNOWN)
                .birthPlace(null)
                .knownAs(knownAs)
                .photoUrl(image == null ? null : image.large())
                .externalId(externalId)
                .source(Source.ANILIST)
                .personTranslation(List.of())
                .build();
    }

    private static String resolveName(CharacterName name) {
        if (name == null) {
            return null;
        }
        if (hasText(name.full())) {
            return name.full();
        }
        return hasText(name.nativeName()) ? name.nativeName() : null;
    }

    private static String characterName(CharacterName name) {
        return name == null ? null : name.full();
    }

    private static String normalize(String role) {
        if (role == null) {
            return null;
        }
        String withoutSuffix = PARENTHESIZED_SUFFIX.matcher(role).replaceAll("");
        String collapsed = WHITESPACE.matcher(withoutSuffix.trim()).replaceAll(" ");
        return collapsed.isEmpty() ? null : collapsed;
    }

    private void saveUnknownCareer(Long externalId, String role) {
        failedRecordsRepository.saveFailedRecord(
                failedRecordFactory.getUnknownDictionaryKeyFailedRecord(
                        EntityType.RELATIONSHIP, externalId, DictionaryType.CAREER, role));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static <T> List<T> nullSafe(List<T> values) {
        return values == null ? List.of() : values;
    }

    private record RoleKey(
            Long personExternalId,
            Short careerId,
            String characterName,
            Short languageId
    ) {
    }
}
