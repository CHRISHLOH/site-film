package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.dictionaries.Career;

import java.util.List;

/**
 * Резолв словарей AniList (source = 2) через dictionary_external_mappings.
 * AniList-жанры приходят именами, поэтому резолв идёт по external_key,
 * а не через {@code DictionaryRegistry.getGenre} (там ключ — Integer externalId).
 *
 * <p>Неизвестный ключ не является ошибкой на этом уровне: возвращается пустой
 * список/null, failed-record пишет вызывающий код.
 */
public interface AnilistDictionaryPort {

    /**
     * Канонические id жанров по имени AniList (entity_type = 1).
     * Неизвестное имя — пустой список.
     */
    List<Short> genreIdsByName(String name);

    /**
     * Канонические id тегов по id тега AniList (entity_type = 6).
     * Неизвестный id — пустой список.
     */
    List<Short> tagIdsByAnilistId(Long tagId);

    /**
     * Канонический id SOURCE-тега по значению AniList Media.source
     * (entity_type = 6, external_key = "SOURCE:&lt;enum&gt;").
     * ANIME/OTHER/неизвестное значение — null.
     */
    Short sourceTagId(String sourceEnum);

    /**
     * Канонический id жанра по его коду (content_service.genres.code).
     * Неизвестный код — null.
     */
    Short genreIdByCode(String code);

    /**
     * Каноническая должность по нормализованной роли стаффа AniList
     * (entity_type = 2, source = 2, external_key = "ANILIST:&lt;role&gt;").
     * Неизвестная роль — null.
     */
    Career careerByRole(String normalizedRole);

    /**
     * Канонический id типа связи по коду AniList (entity_type = 9, source = 2).
     * Неизвестный код — null.
     */
    Short relationTypeId(String relationType);
}
