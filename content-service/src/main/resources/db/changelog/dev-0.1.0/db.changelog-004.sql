--liquibase formatted sql

--changeset author:29 runOnChange:false
--comment: Add series status to series details
ALTER TABLE content_service.series_details
    ADD COLUMN IF NOT EXISTS series_status SMALLINT;
