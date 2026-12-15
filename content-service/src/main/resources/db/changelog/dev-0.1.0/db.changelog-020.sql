--liquibase formatted sql

-- SOURCE-теги AniList: новые значения category = 7 и маппинги AniList `Media.source`.
-- Ключ source-маппинга — с префиксом SOURCE: (бриф C4). entity_type = 6 (TAG), source = 2 (ANILIST).
-- Существующие SOURCE-теги («Based on a Manga», «Based on a Novel» и т.д.) не пересоздаются:
-- вставка пропускает имена, уже присутствующие по en-US (uk_tag_en_us).

--changeset site-film:seed-anilist-source-tags
--comment: Новые SOURCE-теги AniList (category 7), 6 локалей; существующие по en-US не дублируются
INSERT INTO content_service.tag (category, is_general_spoiler, tag_translations, description_translations)
SELECT 7, FALSE, v.tag_translations, v.description_translations
FROM (VALUES
    ('Original Work',
     '{"en-US": "Original Work", "de-DE": "Originalwerk", "fr-FR": "Œuvre originale", "es-ES": "Obra original", "ru-RU": "Оригинальная работа", "ja-JP": "オリジナル作品"}'::jsonb,
     '{"en-US": "An original production not based on another work", "de-DE": "Eine Eigenproduktion, die nicht auf einem anderen Werk basiert", "fr-FR": "Une production originale qui n''est pas adaptée d''une autre œuvre", "es-ES": "Una producción original que no se basa en otra obra", "ru-RU": "Оригинальная работа, не основанная на другом произведении", "ja-JP": "他の作品を原作としないオリジナル作品"}'::jsonb),
    ('Based on a Visual Novel',
     '{"en-US": "Based on a Visual Novel", "de-DE": "Nach einer Visual Novel", "fr-FR": "D''après un visual novel", "es-ES": "Basado en una novela visual", "ru-RU": "По визуальной новелле", "ja-JP": "ビジュアルノベル原作"}'::jsonb,
     '{"en-US": "Adapted from an interactive story game", "de-DE": "Adaption eines interaktiven Erzählspiels", "fr-FR": "Adapté d''un jeu narratif interactif", "es-ES": "Adaptado de un juego narrativo interactivo", "ru-RU": "Экранизация интерактивной сюжетной игры", "ja-JP": "対話型の物語ゲームを原作とする"}'::jsonb),
    ('Based on a Doujinshi',
     '{"en-US": "Based on a Doujinshi", "de-DE": "Nach einem Doujinshi", "fr-FR": "D''après un dōjinshi", "es-ES": "Basado en un dōjinshi", "ru-RU": "По додзинси", "ja-JP": "同人誌原作"}'::jsonb,
     '{"en-US": "Adapted from a self-published work", "de-DE": "Adaption eines selbst veröffentlichten Werks", "fr-FR": "Adapté d''une œuvre auto-éditée", "es-ES": "Adaptado de una obra autoeditada", "ru-RU": "Экранизация самостоятельно изданного произведения", "ja-JP": "自主制作で発表された作品を原作とする"}'::jsonb),
    ('Based on a Live-Action Work',
     '{"en-US": "Based on a Live-Action Work", "de-DE": "Nach einem Realfilm", "fr-FR": "D''après une œuvre en prises de vues réelles", "es-ES": "Basado en una obra de imagen real", "ru-RU": "По игровому кино", "ja-JP": "実写作品原作"}'::jsonb,
     '{"en-US": "Adapted from a live-action film or series", "de-DE": "Adaption eines Realfilms oder einer Realserie", "fr-FR": "Adapté d''un film ou d''une série en prises de vues réelles", "es-ES": "Adaptado de una película o serie de imagen real", "ru-RU": "Экранизация игрового фильма или сериала", "ja-JP": "実写映画や実写ドラマを原作とする"}'::jsonb),
    ('Based on a Board or Card Game',
     '{"en-US": "Based on a Board or Card Game", "de-DE": "Nach einem Brett- oder Kartenspiel", "fr-FR": "D''après un jeu de société ou de cartes", "es-ES": "Basado en un juego de mesa o de cartas", "ru-RU": "По настольной или карточной игре", "ja-JP": "ボードゲーム・カードゲーム原作"}'::jsonb,
     '{"en-US": "Adapted from a board game or card game", "de-DE": "Adaption eines Brett- oder Kartenspiels", "fr-FR": "Adapté d''un jeu de société ou de cartes", "es-ES": "Adaptado de un juego de mesa o de cartas", "ru-RU": "Экранизация настольной или карточной игры", "ja-JP": "ボードゲームやカードゲームを原作とする"}'::jsonb),
    ('Based on a Picture Book',
     '{"en-US": "Based on a Picture Book", "de-DE": "Nach einem Bilderbuch", "fr-FR": "D''après un album illustré", "es-ES": "Basado en un libro ilustrado", "ru-RU": "По книге-картинке", "ja-JP": "絵本原作"}'::jsonb,
     '{"en-US": "Adapted from a picture book", "de-DE": "Adaption eines Bilderbuchs", "fr-FR": "Adapté d''un album illustré", "es-ES": "Adaptado de un libro ilustrado", "ru-RU": "Экранизация книги-картинки", "ja-JP": "絵本を原作とする"}'::jsonb),
    ('Based on a Multimedia Project',
     '{"en-US": "Based on a Multimedia Project", "de-DE": "Nach einem Multimediaprojekt", "fr-FR": "D''après un projet multimédia", "es-ES": "Basado en un proyecto multimedia", "ru-RU": "По мультимедийному проекту", "ja-JP": "メディアミックス原作"}'::jsonb,
     '{"en-US": "Adapted from a multimedia project spanning several media", "de-DE": "Adaption eines Multimediaprojekts über mehrere Medien", "fr-FR": "Adapté d''un projet multimédia couvrant plusieurs médias", "es-ES": "Adaptado de un proyecto multimedia que abarca varios medios", "ru-RU": "Экранизация мультимедийного проекта, охватывающего несколько видов медиа", "ja-JP": "複数の媒体に展開するメディアミックス企画を原作とする"}'::jsonb)
) AS v(en_name, tag_translations, description_translations)
WHERE NOT EXISTS (
    SELECT 1
    FROM content_service.tag t
    WHERE t.tag_translations->>'en-US' = v.en_name
);

--changeset site-film:seed-anilist-source-mappings
--comment: Маппинг AniList Media.source (source 2) на SOURCE-теги (entity_type 6); ANIME и OTHER без тега
INSERT INTO content_service.dictionary_external_mappings (entity_type, canonical_id, source, external_key)
SELECT 6, t.id, 2, m.external_key
FROM (VALUES
    ('SOURCE:ORIGINAL', 'Original Work'),
    ('SOURCE:MANGA', 'Based on a Manga'),
    ('SOURCE:LIGHT_NOVEL', 'Based on a Light Novel'),
    ('SOURCE:VISUAL_NOVEL', 'Based on a Visual Novel'),
    ('SOURCE:VIDEO_GAME', 'Based on a Video Game'),
    ('SOURCE:NOVEL', 'Based on a Novel'),
    ('SOURCE:WEB_NOVEL', 'Based on a Web Novel'),
    ('SOURCE:DOUJINSHI', 'Based on a Doujinshi'),
    ('SOURCE:COMIC', 'Based on a Comic Book'),
    ('SOURCE:LIVE_ACTION', 'Based on a Live-Action Work'),
    ('SOURCE:GAME', 'Based on a Board or Card Game'),
    ('SOURCE:PICTURE_BOOK', 'Based on a Picture Book'),
    ('SOURCE:MULTIMEDIA_PROJECT', 'Based on a Multimedia Project')
) AS m(external_key, en_name)
JOIN content_service.tag t ON t.tag_translations->>'en-US' = m.en_name
ON CONFLICT DO NOTHING;

--changeset site-film:verify-anilist-source-mappings splitStatements:false
--comment: Страховка: ровно 13 SOURCE-маппингов, все 13 ключей и все 7 имён тегов на месте
DO $$
DECLARE
    cnt INT;
    missing TEXT;
BEGIN
    SELECT count(*) INTO cnt
    FROM content_service.dictionary_external_mappings
    WHERE entity_type = 6 AND source = 2 AND external_key LIKE 'SOURCE:%';

    IF cnt <> 13 THEN
        RAISE EXCEPTION 'AniList SOURCE mappings: expected 13 rows, found %', cnt;
    END IF;

    SELECT string_agg(k.external_key, ', ') INTO missing
    FROM (VALUES
        ('SOURCE:ORIGINAL'),
        ('SOURCE:MANGA'),
        ('SOURCE:LIGHT_NOVEL'),
        ('SOURCE:VISUAL_NOVEL'),
        ('SOURCE:VIDEO_GAME'),
        ('SOURCE:NOVEL'),
        ('SOURCE:WEB_NOVEL'),
        ('SOURCE:DOUJINSHI'),
        ('SOURCE:COMIC'),
        ('SOURCE:LIVE_ACTION'),
        ('SOURCE:GAME'),
        ('SOURCE:PICTURE_BOOK'),
        ('SOURCE:MULTIMEDIA_PROJECT')
    ) AS k(external_key)
    WHERE NOT EXISTS (
        SELECT 1
        FROM content_service.dictionary_external_mappings m
        WHERE m.entity_type = 6
          AND m.source = 2
          AND m.external_key = k.external_key
    );

    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'AniList SOURCE mappings: missing keys %', missing;
    END IF;

    SELECT string_agg(t.en_name, ', ') INTO missing
    FROM (VALUES
        ('Original Work'),
        ('Based on a Visual Novel'),
        ('Based on a Doujinshi'),
        ('Based on a Live-Action Work'),
        ('Based on a Board or Card Game'),
        ('Based on a Picture Book'),
        ('Based on a Multimedia Project')
    ) AS t(en_name)
    WHERE NOT EXISTS (
        SELECT 1
        FROM content_service.tag tag
        WHERE tag.tag_translations->>'en-US' = t.en_name
    );

    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'AniList SOURCE tags: missing tags %', missing;
    END IF;
END $$;
