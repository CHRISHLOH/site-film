--liquibase formatted sql

--changeset site-film:add-not-rated-canonical
--comment: Канонический рейтинг «Not Rated» (id 6, code NR): отсутствие рейтинга — это не 0+
INSERT INTO content_service.age_ratings (id, code)
VALUES (6, 'NR')
ON CONFLICT (code) DO NOTHING;

--comment: Сдвиг identity-последовательности после сида с явным id (образец 013)
SELECT setval(pg_get_serial_sequence('content_service.age_ratings', 'id'),
              (SELECT MAX(id) FROM content_service.age_ratings));

--changeset site-film:remap-no-rating-to-nr
--comment: Ключи «рейтинга нет» (NR/Unrated/Exempt) больше не схлопываются в 0+, а ведут в NR (id 6)
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 6
WHERE entity_type = 5 AND source = 1
  AND external_key IN (
      'AU:E',
      'BG:Unrated',
      'CA:E',
      'CA:Exempt',
      'CA-QC:NR',
      'DK:F',
      'DK:NR',
      'ES:NR',
      'FR:NR',
      'HU:NR',
      'HU:Unrated',
      'IL:E',
      'IT:NR',
      'KR:Exempt',
      'LT:NR',
      'MA:NR',
      'MY:NR',
      'NL:NR',
      'NO:NR',
      'PH:NR',
      'PR:NR',
      'PT:NR',
      'RU:NR',
      'SE:NR',
      'SK:NR',
      'US:NR',
      'VI:NR'
  );

--changeset site-film:remap-banned-to-18
--comment: Запрещённые/экстремальные сертификации — это не «нет рейтинга», а 18+
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1
  AND external_key IN ('AU:RC', 'FI:KK', 'TH:-', 'TH:Banned', 'ZA:XX');

--changeset site-film:fix-wrong-certifications
--comment: Исправление перепутанных и неверных сертификаций сида 006 (013 эти ключи не трогал)
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1 AND external_key = 'PR:R';

UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1 AND external_key = 'PR:NC-17';

UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1 AND external_key = 'VI:R';

UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1 AND external_key = 'VI:NC-17';

--comment: US:R = 17 лет (без сопровождения) -> 18+; перекрывает 013, где было 4
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1 AND external_key = 'US:R';

--comment: Индия A — Adults only (18+)
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1 AND external_key = 'IN:A';

--comment: Мексика C — только для взрослых (18+)
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1 AND external_key = 'MX:C';

--comment: Канада C (детская телепрограмма 2-7 лет) — это 0+, а не 18+
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 1
WHERE entity_type = 5 AND source = 1 AND external_key = 'CA:C';

--comment: Канада A — adults-only 18+ (эксплицитный контент), а не 0+
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1 AND external_key = 'CA:A';

--changeset site-film:round-up-age-buckets
--comment: Строгое округление возраста ВВЕРХ: бакет = наименьший из {0,6,12,16,18} >= min_age
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 4
WHERE entity_type = 5 AND source = 1
  AND external_key IN (
      'US:TV-14',
      'GB:15',
      'IE:15',
      'IE:15A',
      'JP:R15+',
      'KR:15',
      'AU:MA 15+',
      'AU:AV 15+',
      'BR:14',
      'MX:B-15',
      'CA:14+',
      'CA:14A',
      'IN:U/A 13+',
      'US:PG-13',
      'PR:PG-13',
      'VI:PG-13',
      'PR:TV-14',
      'VI:TV-14'
  );

UPDATE content_service.dictionary_external_mappings
SET canonical_id = 3
WHERE entity_type = 5 AND source = 1
  AND external_key IN (
      'BR:10',
      'FR:10',
      'KR:7',
      'US:TV-Y7',
      'PR:TV-Y7',
      'VI:TV-Y7',
      'CA:C8',
      'IN:U/A 7+'
  );

--comment: R = 17 лет -> 18+ (PR:R и VI:R исправлены выше, US:R перекрывает 013)
UPDATE content_service.dictionary_external_mappings
SET canonical_id = 5
WHERE entity_type = 5 AND source = 1
  AND external_key IN ('US:R', 'PR:R', 'VI:R');

--changeset site-film:verify-age-rating-mappings splitStatements:false
--comment: Страховка: NR-ключи и все изменённые сертификации должны остаться смапленными на ожидаемые canonical_id
DO $$
DECLARE
    cnt INT;
    bad TEXT;
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM content_service.age_ratings WHERE id = 6 AND code = 'NR'
    ) THEN
        RAISE EXCEPTION 'age_ratings: canonical NR (id = 6) is missing';
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.dictionary_external_mappings
    WHERE entity_type = 5 AND source = 1;
    IF cnt < 381 THEN
        RAISE EXCEPTION 'Age rating mappings: expected at least 381 rows, found %', cnt;
    END IF;

    SELECT count(*) INTO cnt
    FROM content_service.dictionary_external_mappings
    WHERE entity_type = 5 AND source = 1
      AND canonical_id = 6
      AND external_key IN (
          'AU:E',
          'BG:Unrated',
          'CA:E',
          'CA:Exempt',
          'CA-QC:NR',
          'DK:F',
          'DK:NR',
          'ES:NR',
          'FR:NR',
          'HU:NR',
          'HU:Unrated',
          'IL:E',
          'IT:NR',
          'KR:Exempt',
          'LT:NR',
          'MA:NR',
          'MY:NR',
          'NL:NR',
          'NO:NR',
          'PH:NR',
          'PR:NR',
          'PT:NR',
          'RU:NR',
          'SE:NR',
          'SK:NR',
          'US:NR',
          'VI:NR'
      );
    IF cnt <> 27 THEN
        RAISE EXCEPTION 'No-rating mappings: expected 27 keys mapped to NR (6), found %', cnt;
    END IF;

    SELECT string_agg(e.external_key || ' -> ' || COALESCE(m.canonical_id::text, 'missing'), ', ' ORDER BY e.external_key)
    INTO bad
    FROM (VALUES
        ('AU:E', 6),
        ('BG:Unrated', 6),
        ('CA:E', 6),
        ('CA:Exempt', 6),
        ('CA-QC:NR', 6),
        ('DK:F', 6),
        ('DK:NR', 6),
        ('ES:NR', 6),
        ('FR:NR', 6),
        ('HU:NR', 6),
        ('HU:Unrated', 6),
        ('IL:E', 6),
        ('IT:NR', 6),
        ('KR:Exempt', 6),
        ('LT:NR', 6),
        ('MA:NR', 6),
        ('MY:NR', 6),
        ('NL:NR', 6),
        ('NO:NR', 6),
        ('PH:NR', 6),
        ('PR:NR', 6),
        ('PT:NR', 6),
        ('RU:NR', 6),
        ('SE:NR', 6),
        ('SK:NR', 6),
        ('US:NR', 6),
        ('VI:NR', 6),
        ('AU:RC', 5),
        ('FI:KK', 5),
        ('TH:-', 5),
        ('TH:Banned', 5),
        ('ZA:XX', 5),
        ('PR:R', 5),
        ('PR:NC-17', 5),
        ('VI:R', 5),
        ('VI:NC-17', 5),
        ('US:R', 5),
        ('IN:A', 5),
        ('MX:C', 5),
        ('CA:C', 1),
        ('CA:A', 5),
        ('CA:18A', 5),
        ('US:TV-14', 4),
        ('GB:15', 4),
        ('IE:15', 4),
        ('IE:15A', 4),
        ('JP:R15+', 4),
        ('KR:15', 4),
        ('AU:MA 15+', 4),
        ('AU:AV 15+', 4),
        ('BR:14', 4),
        ('MX:B-15', 4),
        ('CA:14+', 4),
        ('CA:14A', 4),
        ('IN:U/A 13+', 4),
        ('US:PG-13', 4),
        ('PR:PG-13', 4),
        ('VI:PG-13', 4),
        ('PR:TV-14', 4),
        ('VI:TV-14', 4),
        ('BR:10', 3),
        ('FR:10', 3),
        ('KR:7', 3),
        ('US:TV-Y7', 3),
        ('PR:TV-Y7', 3),
        ('VI:TV-Y7', 3),
        ('CA:C8', 3),
        ('IN:U/A 7+', 3)
    ) AS e(external_key, expected_id)
    LEFT JOIN content_service.dictionary_external_mappings m
        ON m.entity_type = 5 AND m.source = 1 AND m.external_key = e.external_key
    WHERE m.canonical_id IS DISTINCT FROM e.expected_id;

    IF bad IS NOT NULL THEN
        RAISE EXCEPTION 'Wrong age rating mappings: %', bad;
    END IF;
END $$;
