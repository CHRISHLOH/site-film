--liquibase formatted sql

--changeset site-film:delete-adult-lgbtq-tags
--comment: Удаление тегов Adult Content, LGBTQ+ Themes, Gender Roles (решение владельца 2026-12-14). Сначала маппинги, затем junction-строки, затем сами теги
DELETE FROM content_service.dictionary_external_mappings
WHERE entity_type = 6
  AND canonical_id IN (
      SELECT id FROM content_service.tag
      WHERE tag_translations->>'en-US' IN ('Adult Content', 'LGBTQ+ Themes', 'Gender Roles')
  );

DELETE FROM content_service.content_tags
WHERE tag_id IN (
    SELECT id FROM content_service.tag
    WHERE tag_translations->>'en-US' IN ('Adult Content', 'LGBTQ+ Themes', 'Gender Roles')
);

DELETE FROM content_service.tag
WHERE tag_translations->>'en-US' IN ('Adult Content', 'LGBTQ+ Themes', 'Gender Roles');

--changeset site-film:delete-hentai-genre
--comment: Удаление жанра Hentai (Ecchi остаётся). Сначала маппинги, затем junction-строки, затем сам жанр
DELETE FROM content_service.dictionary_external_mappings
WHERE entity_type = 1
  AND canonical_id IN (
      SELECT id FROM content_service.genres WHERE code = 'hentai'
  );

DELETE FROM content_service.content_genres
WHERE genre_id IN (
    SELECT id FROM content_service.genres WHERE code = 'hentai'
);

DELETE FROM content_service.genres
WHERE code = 'hentai';

--changeset site-film:fix-ja-jp-languages
--comment: Исправление битых ja-JP переводов языков tw (Twi) и gd (Gaelic)
UPDATE content_service.languages
SET translations = jsonb_set(translations, '{ja-JP}', '"トゥイ語"')
WHERE iso_639_1 = 'tw';

UPDATE content_service.languages
SET translations = jsonb_set(translations, '{ja-JP}', '"ゲール語"')
WHERE iso_639_1 = 'gd';

--changeset site-film:drop-series-details-defaults
--comment: Убираем DEFAULT 1 у series_details.total_seasons/total_episodes; существующие значения строк не меняем
ALTER TABLE content_service.series_details ALTER COLUMN total_seasons DROP DEFAULT;
ALTER TABLE content_service.series_details ALTER COLUMN total_episodes DROP DEFAULT;

--changeset site-film:verify-tag-genre-cleanup splitStatements:false
--comment: Проверка результата чистки тегов/жанров и мелких фиксов данных
DO $$
DECLARE
    cnt INT;
BEGIN
    SELECT count(*) INTO cnt
    FROM content_service.tag
    WHERE tag_translations->>'en-US' IN ('Adult Content', 'LGBTQ+ Themes', 'Gender Roles');
    IF cnt > 0 THEN
        RAISE EXCEPTION 'Tags Adult Content/LGBTQ+ Themes/Gender Roles still present: % rows', cnt;
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.genres
    WHERE code = 'hentai';
    IF cnt > 0 THEN
        RAISE EXCEPTION 'Genre hentai still present: % rows', cnt;
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.genres
    WHERE code = 'ecchi';
    IF cnt <> 1 THEN
        RAISE EXCEPTION 'Genre ecchi must be present exactly once, found % rows', cnt;
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.tag
    WHERE tag_translations->>'en-US' = 'Polyamory';
    IF cnt <> 1 THEN
        RAISE EXCEPTION 'Tag Polyamory must be present exactly once, found % rows', cnt;
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.tag
    WHERE tag_translations->>'en-US' = 'Forbidden Love';
    IF cnt <> 1 THEN
        RAISE EXCEPTION 'Tag Forbidden Love must be present exactly once, found % rows', cnt;
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.dictionary_external_mappings m
    WHERE m.entity_type = 6
      AND NOT EXISTS (
          SELECT 1 FROM content_service.tag t WHERE t.id = m.canonical_id
      );
    IF cnt > 0 THEN
        RAISE EXCEPTION 'Orphan tag mappings: % rows with canonical_id absent from tag', cnt;
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.dictionary_external_mappings m
    WHERE m.entity_type = 1
      AND NOT EXISTS (
          SELECT 1 FROM content_service.genres g WHERE g.id = m.canonical_id
      );
    IF cnt > 0 THEN
        RAISE EXCEPTION 'Orphan genre mappings: % rows with canonical_id absent from genres', cnt;
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.content_tags ct
    WHERE NOT EXISTS (
        SELECT 1 FROM content_service.tag t WHERE t.id = ct.tag_id
    );
    IF cnt > 0 THEN
        RAISE EXCEPTION 'Orphan content_tags rows: % rows with tag_id absent from tag', cnt;
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.content_genres cg
    WHERE NOT EXISTS (
        SELECT 1 FROM content_service.genres g WHERE g.id = cg.genre_id
    );
    IF cnt > 0 THEN
        RAISE EXCEPTION 'Orphan content_genres rows: % rows with genre_id absent from genres', cnt;
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.languages
    WHERE iso_639_1 = 'tw' AND translations->>'ja-JP' IS DISTINCT FROM 'トゥイ語';
    IF cnt > 0 THEN
        RAISE EXCEPTION 'Language tw ja-JP is not トゥイ語';
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.languages
    WHERE iso_639_1 = 'gd' AND translations->>'ja-JP' IS DISTINCT FROM 'ゲール語';
    IF cnt > 0 THEN
        RAISE EXCEPTION 'Language gd ja-JP is not ゲール語';
    END IF;

    SELECT count(*) INTO cnt
    FROM information_schema.columns
    WHERE table_schema = 'content_service'
      AND table_name = 'series_details'
      AND column_name IN ('total_seasons', 'total_episodes')
      AND column_default IS NOT NULL;
    IF cnt > 0 THEN
        RAISE EXCEPTION 'series_details total_seasons/total_episodes still have DEFAULT: % columns', cnt;
    END IF;
END $$;
