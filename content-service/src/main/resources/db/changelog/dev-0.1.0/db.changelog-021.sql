--liquibase formatted sql

-- Роли стаффа AniList: недостающие аниме-роли в careers и маппинги
-- ANILIST:<normalized role> -> careers (entity_type = 2, source = 2).
-- Существующие careers не дублируются: вставка пропускает имена, уже
-- присутствующие по translations->>'en-US'.

--changeset site-film:seed-anilist-careers
--comment: Новые аниме-роли AniList в careers (6 локалей); существующие по en-US не дублируются
INSERT INTO content_service.careers (type, translations)
SELECT v.type, v.translations
FROM (VALUES
    (7, '{"en-US": "Original Creator", "de-DE": "Originalautor", "fr-FR": "Créateur original", "es-ES": "Creador original", "ru-RU": "Оригинальный автор", "ja-JP": "原作"}'::jsonb),
    (12, '{"en-US": "Character Design", "de-DE": "Charakterdesign", "fr-FR": "Conception des personnages", "es-ES": "Diseño de personajes", "ru-RU": "Дизайн персонажей", "ja-JP": "キャラクターデザイン"}'::jsonb),
    (10, '{"en-US": "Chief Animation Director", "de-DE": "Chefanimationsregisseur", "fr-FR": "Réalisateur en chef de l''animation", "es-ES": "Director jefe de animación", "ru-RU": "Главный режиссёр анимации", "ja-JP": "総作画監督"}'::jsonb),
    (12, '{"en-US": "Art Director", "de-DE": "Art Director", "fr-FR": "Directeur artistique", "es-ES": "Director de arte", "ru-RU": "Арт-директор", "ja-JP": "美術監督"}'::jsonb),
    (6, '{"en-US": "Episode Director", "de-DE": "Episodenregisseur", "fr-FR": "Réalisateur d''épisode", "es-ES": "Director de episodio", "ru-RU": "Режиссёр серии", "ja-JP": "エピソード監督"}'::jsonb),
    (12, '{"en-US": "Color Design", "de-DE": "Farbdesign", "fr-FR": "Conception des couleurs", "es-ES": "Diseño de color", "ru-RU": "Цветовой дизайн", "ja-JP": "色彩設計"}'::jsonb),
    (12, '{"en-US": "Background Art", "de-DE": "Hintergrundkunst", "fr-FR": "Art des arrière-plans", "es-ES": "Arte de fondo", "ru-RU": "Фоновая графика", "ja-JP": "背景美術"}'::jsonb),
    (10, '{"en-US": "In-Between Animation", "de-DE": "Zwischenanimation", "fr-FR": "Animation intermédiaire", "es-ES": "Animación intermedia", "ru-RU": "Промежуточная анимация", "ja-JP": "動画"}'::jsonb),
    (10, '{"en-US": "Animation Check", "de-DE": "Animationsprüfung", "fr-FR": "Vérification de l''animation", "es-ES": "Verificación de animación", "ru-RU": "Проверка анимации", "ja-JP": "動画検査"}'::jsonb),
    (12, '{"en-US": "Mechanical Design", "de-DE": "Mechanikdesign", "fr-FR": "Conception mécanique", "es-ES": "Diseño mecánico", "ru-RU": "Дизайн механики", "ja-JP": "メカニックデザイン"}'::jsonb),
    (10, '{"en-US": "CG Director", "de-DE": "CG-Regisseur", "fr-FR": "Réalisateur CG", "es-ES": "Director CG", "ru-RU": "CG-режиссёр", "ja-JP": "CG監督"}'::jsonb),
    (9, '{"en-US": "Theme Song Composition", "de-DE": "Komposition des Titellieds", "fr-FR": "Composition du générique", "es-ES": "Composición del tema", "ru-RU": "Композиция темы", "ja-JP": "主題歌作曲"}'::jsonb),
    (9, '{"en-US": "ADR Director", "de-DE": "ADR-Regisseur", "fr-FR": "Réalisateur ADR", "es-ES": "Director de ADR", "ru-RU": "Режиссёр озвучания", "ja-JP": "ADR監督"}'::jsonb),
    (6, '{"en-US": "Voice Director", "de-DE": "Synchronregisseur", "fr-FR": "Directeur de doublage", "es-ES": "Director de doblaje", "ru-RU": "Режиссёр озвучки", "ja-JP": "ボイスディレクター"}'::jsonb),
    (11, '{"en-US": "Photography", "de-DE": "Fotografie", "fr-FR": "Photographie", "es-ES": "Fotografía", "ru-RU": "Операторская работа", "ja-JP": "撮影"}'::jsonb)
) AS v(type, translations)
WHERE NOT EXISTS (
    SELECT 1
    FROM content_service.careers c
    WHERE c.translations->>'en-US' = v.translations->>'en-US'
);

--changeset site-film:seed-anilist-career-mappings
--comment: Маппинг нормализованных ролей стаффа AniList (source 2) на careers (entity_type 2)
INSERT INTO content_service.dictionary_external_mappings (entity_type, canonical_id, source, external_key)
SELECT 2, c.id, 2, 'ANILIST:' || m.role
FROM (VALUES
    ('Director'),
    ('Series Director'),
    ('Assistant Director'),
    ('Co-Director'),
    ('Music'),
    ('Original Story'),
    ('Original Concept'),
    ('Key Animation'),
    ('Animation Director'),
    ('Series Composition'),
    ('Script'),
    ('Screenplay'),
    ('Storyboard'),
    ('Producer'),
    ('Executive Producer'),
    ('Sound Director'),
    ('Editor'),
    ('Director of Photography'),
    ('Theme Song Performance'),
    ('Sound Effects'),
    ('Public Relations'),
    ('Production Assistant'),
    ('Production Manager'),
    ('3D Director'),
    ('Special Effects'),
    ('Costume Design'),
    ('Casting'),
    ('Line Producer'),
    ('Music Producer'),
    ('Foley'),
    ('Sound Editor'),
    ('Dialogue Editor'),
    ('Animation Supervisor'),
    ('Online Editor'),
    ('Story'),
    ('Creature Design'),
    ('Original Creator'),
    ('Character Design'),
    ('Chief Animation Director'),
    ('Art Director'),
    ('Episode Director'),
    ('Color Design'),
    ('Background Art'),
    ('In-Between Animation'),
    ('Animation Check'),
    ('Mechanical Design'),
    ('CG Director'),
    ('Theme Song Composition'),
    ('ADR Director'),
    ('Voice Director'),
    ('Photography')
) AS m(role)
JOIN content_service.careers c ON c.translations->>'en-US' = m.role
ON CONFLICT DO NOTHING;

--changeset site-film:verify-anilist-career-mappings splitStatements:false
--comment: Страховка: ровно 51 ANILIST-маппинг ролей, все 15 новых careers и все 51 ключей на месте
DO $$
DECLARE
    cnt INT;
    missing TEXT;
BEGIN
    SELECT count(*) INTO cnt
    FROM content_service.dictionary_external_mappings
    WHERE entity_type = 2 AND source = 2 AND external_key LIKE 'ANILIST:%';

    IF cnt <> 51 THEN
        RAISE EXCEPTION 'AniList career mappings: expected 51 rows, found %', cnt;
    END IF;

    SELECT string_agg(c.en_name, ', ') INTO missing
    FROM (VALUES
        ('Original Creator'),
        ('Character Design'),
        ('Chief Animation Director'),
        ('Art Director'),
        ('Episode Director'),
        ('Color Design'),
        ('Background Art'),
        ('In-Between Animation'),
        ('Animation Check'),
        ('Mechanical Design'),
        ('CG Director'),
        ('Theme Song Composition'),
        ('ADR Director'),
        ('Voice Director'),
        ('Photography')
    ) AS c(en_name)
    WHERE NOT EXISTS (
        SELECT 1
        FROM content_service.careers career
        WHERE career.translations->>'en-US' = c.en_name
    );

    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'AniList careers: missing careers %', missing;
    END IF;

    SELECT string_agg(m.role, ', ') INTO missing
    FROM (VALUES
        ('Director'),
        ('Series Director'),
        ('Assistant Director'),
        ('Co-Director'),
        ('Music'),
        ('Original Story'),
        ('Original Concept'),
        ('Key Animation'),
        ('Animation Director'),
        ('Series Composition'),
        ('Script'),
        ('Screenplay'),
        ('Storyboard'),
        ('Producer'),
        ('Executive Producer'),
        ('Sound Director'),
        ('Editor'),
        ('Director of Photography'),
        ('Theme Song Performance'),
        ('Sound Effects'),
        ('Public Relations'),
        ('Production Assistant'),
        ('Production Manager'),
        ('3D Director'),
        ('Special Effects'),
        ('Costume Design'),
        ('Casting'),
        ('Line Producer'),
        ('Music Producer'),
        ('Foley'),
        ('Sound Editor'),
        ('Dialogue Editor'),
        ('Animation Supervisor'),
        ('Online Editor'),
        ('Story'),
        ('Creature Design'),
        ('Original Creator'),
        ('Character Design'),
        ('Chief Animation Director'),
        ('Art Director'),
        ('Episode Director'),
        ('Color Design'),
        ('Background Art'),
        ('In-Between Animation'),
        ('Animation Check'),
        ('Mechanical Design'),
        ('CG Director'),
        ('Theme Song Composition'),
        ('ADR Director'),
        ('Voice Director'),
        ('Photography')
    ) AS m(role)
    WHERE NOT EXISTS (
        SELECT 1
        FROM content_service.dictionary_external_mappings mapping
        WHERE mapping.entity_type = 2
          AND mapping.source = 2
          AND mapping.external_key = 'ANILIST:' || m.role
    );

    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'AniList career mappings: missing keys %', missing;
    END IF;
END $$;
