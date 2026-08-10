--liquibase formatted sql

--changeset author:30 runOnChange:false
--comment: Enforce en-US key in careers translations
ALTER TABLE content_service.careers
    ADD CONSTRAINT chk_careers_en_us
    CHECK (translations->>'en-US' IS NOT NULL);
