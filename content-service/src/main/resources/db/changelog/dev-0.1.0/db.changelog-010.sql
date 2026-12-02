--liquibase formatted sql

-- Единая таблица внешних числовых id для всех сущностей (контент, персоны, коллекции, франшизы, сезоны, эпизоды).
-- Справочники с строковыми ключами (жанры, сертификации, статусы, теги AniList) остаются в dictionary_external_mappings.
-- Связь полиморфная, FK на entity_id нет: при удалении сущности её строки в external_ref чистятся в той же транзакции.

--changeset site-film:create-external-ref
--comment: Единая таблица внешних id сущностей
-- source:      1=TMDB, 2=ANILIST (как в Source обоих сервисов)
-- kind:        пространство id внутри источника: 1=TMDB_MOVIE, 2=TMDB_TV, 3=TMDB_PERSON, 4=TMDB_COLLECTION, 5=TMDB_SEASON, 6=TMDB_EPISODE, 7=ANILIST_MEDIA, 8=ANILIST_CHARACTER, 9=ANILIST_STAFF
-- entity_type: наша сущность: 1=CONTENT, 2=PERSON, 3=COLLECTION, 4=FRANCHISE, 5=SEASON, 6=EPISODE
-- kind обязателен в ключе: у TMDB movie 550 и tv 550 — разные объекты, а entity_type=CONTENT у них общий
CREATE TABLE IF NOT EXISTS content_service.external_ref (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source      SMALLINT NOT NULL,
    kind        SMALLINT NOT NULL,
    external_id BIGINT   NOT NULL,
    entity_type SMALLINT NOT NULL,
    entity_id   BIGINT   NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_external_ref UNIQUE (source, kind, external_id)
);

CREATE INDEX IF NOT EXISTS idx_external_ref_entity ON content_service.external_ref (entity_type, entity_id);

--changeset site-film:migrate-external-ids
--comment: Перенос существующих external_id из persons, collections, franchises, episodes в external_ref
INSERT INTO content_service.external_ref (source, kind, external_id, entity_type, entity_id)
SELECT p.source, CASE p.source WHEN 1 THEN 3 WHEN 2 THEN 9 END, p.external_id, 2, p.id
FROM content_service.persons p
WHERE p.external_id IS NOT NULL AND p.source IN (1, 2)
ON CONFLICT (source, kind, external_id) DO NOTHING;

INSERT INTO content_service.external_ref (source, kind, external_id, entity_type, entity_id)
SELECT c.source, 4, c.external_id, 3, c.id
FROM content_service.collections c
WHERE c.external_id IS NOT NULL AND c.source = 1
ON CONFLICT (source, kind, external_id) DO NOTHING;

-- Франшизы привязываются к коллекциям TMDB; source здесь текстовый, берём только распознанный TMDB
INSERT INTO content_service.external_ref (source, kind, external_id, entity_type, entity_id)
SELECT 1, 4, f.external_id, 4, f.id
FROM content_service.franchises f
WHERE f.external_id IS NOT NULL AND upper(f.source) = 'TMDB'
ON CONFLICT (source, kind, external_id) DO NOTHING;

-- У эпизодов external_id всегда TMDB (колонки source нет)
INSERT INTO content_service.external_ref (source, kind, external_id, entity_type, entity_id)
SELECT 1, 6, e.external_id, 6, e.id
FROM content_service.episodes e
WHERE e.external_id IS NOT NULL
ON CONFLICT (source, kind, external_id) DO NOTHING;

--changeset site-film:drop-legacy-external-ids
--comment: Удаление legacy external_id колонок. Применять только после перевода ETL и content-service на external_ref
ALTER TABLE content_service.persons DROP CONSTRAINT IF EXISTS uk_external_id_persones_source;
DROP INDEX IF EXISTS content_service.idx_persons_external_id;
ALTER TABLE content_service.persons DROP COLUMN IF EXISTS external_id;

ALTER TABLE content_service.collections DROP CONSTRAINT IF EXISTS uk_external_id_collections_source;
ALTER TABLE content_service.collections DROP COLUMN IF EXISTS external_id;

ALTER TABLE content_service.franchises DROP CONSTRAINT IF EXISTS uk_external_id_franchises_source;
ALTER TABLE content_service.franchises DROP COLUMN IF EXISTS external_id;

ALTER TABLE content_service.episodes DROP CONSTRAINT IF EXISTS uk_episodes_external_id;
DROP INDEX IF EXISTS content_service.idx_episodes_external_id;
ALTER TABLE content_service.episodes DROP COLUMN IF EXISTS external_id;
