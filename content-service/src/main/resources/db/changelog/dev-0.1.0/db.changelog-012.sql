--liquibase formatted sql

--changeset site-film:drop-series-status
--comment: Статус контента хранится в content.content_status_id; series_details.series_status дублировал тот же канонический id
ALTER TABLE content_service.series_details DROP COLUMN IF EXISTS series_status;
