--liquibase formatted sql

--changeset author:27 runOnChange:false
--comment: Make episode_translations.title nullable (ETL inserts rows for missing locales without title)
ALTER TABLE content_service.episode_translations
    ALTER COLUMN title DROP NOT NULL;
