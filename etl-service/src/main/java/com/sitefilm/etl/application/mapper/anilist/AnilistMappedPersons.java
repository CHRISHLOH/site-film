package com.sitefilm.etl.application.mapper.anilist;

import com.sitefilm.etl.domain.model.person.Person;

import java.util.List;

/**
 * Результат маппинга персон AniList: доменные персоны и их роли.
 */
public record AnilistMappedPersons(
        List<Person> persons,
        List<AnilistPersonRole> roles
) {
}
