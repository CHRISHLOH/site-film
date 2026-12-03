--liquibase formatted sql

--changeset site-film:add-content-original-language
--comment: Добавление оригинального языка контента (TMDB original_language) со ссылкой на справочник языков
ALTER TABLE content_service.content ADD COLUMN IF NOT EXISTS original_language_id SMALLINT;
ALTER TABLE content_service.content ADD CONSTRAINT fk_content_original_language FOREIGN KEY (original_language_id) REFERENCES content_service.languages(id);
