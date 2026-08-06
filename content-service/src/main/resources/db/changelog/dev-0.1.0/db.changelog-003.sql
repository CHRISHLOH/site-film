--liquibase formatted sql

--changeset author:28 runOnChange:false
--comment: Add episode_type column for TMDB episode type
ALTER TABLE content_service.episodes
    ADD COLUMN IF NOT EXISTS episode_type VARCHAR(30);
