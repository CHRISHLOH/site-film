--liquibase formatted sql

--changeset site-film:add-age-rating-fk splitStatements:false
--comment: FK content.age_rating_id -> age_ratings (колонка есть с 001, ссылки не было)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'fk_content_age_rating'
          AND conrelid = 'content_service.content'::regclass
    ) THEN
        ALTER TABLE content_service.content
            ADD CONSTRAINT fk_content_age_rating
            FOREIGN KEY (age_rating_id)
            REFERENCES content_service.age_ratings (id);
    END IF;
END $$;

--changeset site-film:dict-mappings-pk
--comment: Первичный ключ dictionary_external_mappings.id (колонка identity без PK)
ALTER TABLE content_service.dictionary_external_mappings
    ADD CONSTRAINT pk_dictionary_external_mappings PRIMARY KEY (id);

--changeset site-film:unify-person-locale-length
--comment: Унификация длины locale: person_translations VARCHAR(10) -> VARCHAR(5), как во всех остальных translation-таблицах
ALTER TABLE content_service.person_translations
    ALTER COLUMN locale TYPE VARCHAR(5);

--changeset site-film:fix-ja-jp-translations
--comment: Исправление битых ja-JP переводов жанров и должности Actor
UPDATE content_service.genres SET translations = jsonb_set(translations, '{ja-JP}', '"犯罪"') WHERE code = 'crime';
UPDATE content_service.genres SET translations = jsonb_set(translations, '{ja-JP}', '"ヘンタイ"') WHERE code = 'hentai';
UPDATE content_service.genres SET translations = jsonb_set(translations, '{ja-JP}', '"ソープオペラ"') WHERE code = 'soap';
UPDATE content_service.careers SET translations = jsonb_set(translations, '{ja-JP}', '"俳優"') WHERE type = 4 AND translations->>'en-US' = 'Actor';
