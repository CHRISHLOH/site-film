--liquibase formatted sql

--changeset site-film:fix-age-rating-mappings
--comment: Исправление канонических рейтингов для сертификаций AU/US (ошибки сида db.changelog-006.sql)
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 1
WHERE entity_type = 5 AND source = 1 AND external_key = 'AU:P';

UPDATE content_service.dictionary_external_mappings
SET canonical_id = 2
WHERE entity_type = 5 AND source = 1 AND external_key = 'AU:C';

UPDATE content_service.dictionary_external_mappings
SET canonical_id = 4
WHERE entity_type = 5 AND source = 1 AND external_key = 'US:R';

UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1 AND external_key = 'US:NC-17';

--changeset site-film:setval-canonical-id-sequences
--comment: Сдвиг identity-последовательностей после сидов с явными id (age_ratings 1-5, content_status 1-12)
SELECT setval(pg_get_serial_sequence('content_service.age_ratings', 'id'), (SELECT MAX(id) FROM content_service.age_ratings));
SELECT setval(pg_get_serial_sequence('content_service.content_status', 'id'), (SELECT MAX(id) FROM content_service.content_status));
