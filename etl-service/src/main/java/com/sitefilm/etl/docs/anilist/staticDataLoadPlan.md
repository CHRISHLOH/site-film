# Загрузка статических данных (dictionaries) TMDB ↔ AniList — план

> Документ описывает **что** и **как** мы загружаем в справочные таблицы до старта
> пайплайна, а также **канонические значения и маппинги** провайдер-enum'ов. Реализация
> (код/миграции) здесь **не** пишется — это проект решения для последующих правок.
>
> **Архитектурный source-of-truth** — `anilistTMDBDictionaries.md` (каноническая модель
> TMDB ↔ AniList). Здесь применяем её к частному случаю статической загрузки и к
> канонизации enum-значений. При расхождении за базовое принимаем канонический документ,
> а различие помечаем как точку решения (§2.3, §5, §6).

---

## 1. Цель

Перед запуском основного ETL-пайплайна нужно один раз загрузить **статические
справочные данные** (dictionaries) из обоих провайдеров — TMDB и AniList — в
канонические таблицы `content-service`, чтобы пайплайн контента ссылался на готовые
справочники.

Дополнительно: определить **канонические наборы значений** для провайдер-enum'ов
(status, format, source, season, relations, roles) и правила их маппинга — по образцу
§21 канонического документа — а также ввести таблицу **`anime_details`** для
anime-специфичных атрибутов, которые не подходят фильмам/сериалам.

---

## 2. Текущее состояние

### 2.1. TMDB-справочники — загружаются ✅

`TmdbDictionariesLoadUseCase` → `fetchGenres/fetchCareers/fetchCountries/fetchLanguages`
→ `DictionaryPersistenceService.saveAll` → кэш `DictionaryRegistry`. Покрывает
**genres, careers, countries, languages**.

### 2.2. AniList-справочники — НЕ загружаются ❌

`AnilistDictionariesLoadUseCase` только достаёт `AnilistDictionariesProvider` и возвращает
наружу. Persistence нет; `DictionariesLoadService` — пустая заглушка.

### 2.3. Расхождение «код/схема ↔ канонический документ» (модель провайдер-идентичности)

Канонический документ: словарь (`genres`/`tags`) provider-independent, а
`(source, external_id)` живёт на слое связи/маппинга (`content_genres`, `content_tags`,
`*_provider_map`, §6/§8/§36). Реальность:

| Где | Сейчас | По документу |
|----|--------|--------------|
| `genres` (`GenreRepositoryAdapter`) | `external_id`/`source` **на строке словаря** | на `content_genres` (§6.2) |
| `tags` (`db.changelog-006`) | `(id, external_id, name, source)` | `tags(id,name,description,category)`, провайдер на `content_tags` (§8) |
| `content_tags` | `(content_id, tag_id, rank, is_spoiler)` | + `source`, `external_tag_id` (§8) |
| `content_genres` | `(content_id, genre_id, display_order)` | + `source`, `external_id` (§6.2) |

### 2.4. Что возвращает AniList static-запрос

Из `anilistDictionariesResponse.md`:

| Ключ | Тип | Размер | Комментарий |
|------|-----|--------|-------------|
| `genres` | `string[]` | 19 | строки, **без external_id** |
| `tags` | `Tag[]` | 428 | `id, name, description, category, isGeneralSpoiler, isAdult` |
| `externalLinkSources` | `ExternalLinkSource[]` | 215 | `id, site, type, url, language, color, icon` |
| `mediaTypes` / `mediaFormats` / `mediaStatuses` / `mediaSeasons` / `mediaSources` / `mediaRelations` / `characterRoles` | enum | 2/10/5/4/15/14/3 | controlled vocabularies → §6 |
| `countryCodes` | enum | **null** | статически не грузится |

### 2.5. Релевантное, что УЖЕ есть в коде (важно для согласования)

- **`AnimeDetails` (record)** уже существует:
  `episodes, duration, season, seasonYear, format, source, trailerId, trailerSite,
  startDate, endDate, averageScore, popularity`. Но **таблицы `anime_details` в миграциях
  нет** и persistence нет. Идея пользователя про `anime_details` уже наполовину
  заложена в домене — надо синхронизировать таблицу с этим record (или обогатить record).
- **`ContentStatus` (enum)** есть, но он **TMDB-формный**:
  `RUMORED, PLANNED, IN_PRODUCTION, POST_PRODUCTION, RELEASED, CANCELED,
  RETURNING_SERIES, ENDED, PILOT, UNKNOWN`. **Нет AniList-значений и нет `HIATUS`.**
  Это и закрывает канонизация в §6.2.
- **`ContentType`** = `MOVIE, SERIES` — ок, используем как есть.
- **`content_persons`** НЕ имеет колонки `role` (есть `character_id`, `career_id`,
  `display_order_in_content`) — для AniList-ролей (§6.7) нужен новый столбец.

---

## 3. Сопоставление TMDB ↔ AniList ↔ канонические таблицы

### 3.1. Матрица «что грузим на static-шаге»

| Сущность | TMDB static | AniList static | Каноническая таблица | Статус в БД | Действие |
|----------|-------------|----------------|----------------------|-------------|----------|
| **Genres** | `genre/movie/list`, `genre/tv/list` | `genres` (имя) | `genres` (+ слой связи §2.3) | есть, нужны колонки | Грузим оба; merge §5 |
| **Tags / Keywords** | keywords (per-content, не static) | `tags` | `tags` (+ `content_tags`) | есть (расхождение §2.3) | AniList static — сейчас |
| **Countries** | `configuration/countries` | `countryCodes`=null | `countries` | есть | Только TMDB |
| **Languages** | `configuration/languages` | — | `languages` | есть | Только TMDB |
| **Careers / Jobs** | `configuration/jobs` | — | `careers` | есть | Только TMDB |
| **External link sources** | `watch/providers` | `externalLinkSources` | `external_sources` (§14) | **нет** | Новая таблица §7.3 |
| **enum'ы (type/format/status/season/source/relations/roles)** | частично | `*` | кодовые enum'ы + `content`/`series_details`/`anime_details`/`content_relations`/`content_persons.role` | частично (§4.4/§4.5) | Не справочники — см. §6 |

### 3.2. Куда идут enum-справочники AniList

Это controlled vocabularies — в dictionary-таблицы не грузятся, а отображаются в
**канонические поля/enum'ы** (значения и маппинги — §6): `content.content_type`,
`content.status`, `anime_details.{format,source,season,season_year}`,
`content_relations.relation_type`, `content_persons.role`. В static-load из AniList
реально идут только **genres, tags, externalLinkSources**.

---

## 4. Gap-анализ по схеме БД (changelog `dev-0.1.0`)

### 4.1. `genres` — расхождение код ↔ схема ⚠️
`GenreRepositoryAdapter` пишет/читает `external_id`/`source` + partial-unique индексы,
а миграция `genres` = `(id, translations)`. Блокер + вопрос модели (§2.3/§5).

### 4.2. `tags` — нет metadata и не тот слой
`tags(id, external_id, name, source)`; некуда класть `description`/`category`/`isAdult`
AniList; по документу §8 провайдер должен быть на `content_tags`.

### 4.3. Отсутствующие таблицы-цели
Нет `external_sources` (§14), `content_external_links` (§15), **`anime_details`** (record
уже есть §2.5), `content_relations` (§26), а также
`genre_provider_map`/`tag_provider_map` (Путь 2, §5.1). Для static-load критичны
`external_sources` + развязка genres/tags; `anime_details`/`content_relations` — этап
контента.

### 4.4. `DictionaryRegistry` — кэш жанров по externalId ⚠️
`Cache<Integer,Genre>` по `getExternalId()`; у AniList-жанров id нет → схлопывание в
`null`. Нужен name-based/составной ключ `(source, externalId | name-en-US)`.

### 4.5. `content_persons` — нет колонки `role`
Для MAIN/SUPPORTING/BACKGROUND (§6.7) нужен `role SMALLINT NULL`.

---

## 5. Стратегия мержа жанров/тегов и модель провайдер-идентичности

### 5.1. Два пути
- **Путь 1 — provider-scoped словарь** (как текущий код): `external_id`/`source` на
  строке словаря; TMDB-«Action» и AniList-«Action» — разные строки по `source`.
  Идемпотентно, безопасно, но расходится с §6/§8 документа.
- **Путь 2 — канонический словарь + provider-mapping** (как в документе):
  `genres`/`tags` канонические; идентичность на слое связи (`content_genres.source`,
  `content_tags.external_tag_id`) и/или каталожной `*_provider_map` (§36). Склейка в
  одну запись — **только по явному правилу**, не по имени (§37).

### 5.2. Рекомендация
Цель — Путь 2, но прагматично: **genres/tags сейчас** догоняем схемой под Путь 1
(починить миграцию `genres`, добавить AniList-жанры по name-ключу, расширить `tags`
metadata), **не схлопывая** провайдер-записи по имени. Переход к каноническому
`*_provider_map` — отдельным этапом при требовании единой выдачи. Резолв AniList-жанров
в контенте — name-based ключ в реестре (§4.4).

---

## 6. Канонические значения и маппинги провайдер-enum'ов

Формат как в §21 канонического документа — это **предложение**, значения можно править.
Канонические enum'ы живут в коде (проектная конвенция: `enum + code → SMALLINT`, как
`ContentStatus`/`SeriesType`/`CareerType` с конвертером). В БД — коды `SMALLINT`;
при желании для аудита храним и исходный `provider_status` (§22).

### 6.1. Content Type → `content.content_type` (сущ. `ContentType`)
Базовый тип = `MOVIE | SERIES`. Anime — не отдельный тип, а атрибут (§4/§18 документа).

| AniList `MediaType` + `MediaFormat` | TMDB | canonical |
|---|---|---|
| ANIME + MOVIE | movie endpoint | `MOVIE` |
| ANIME + TV / TV_SHORT / ONA / OVA / SPECIAL / MUSIC | tv endpoint | `SERIES` |
| MANGA / NOVEL / ONE_SHOT | — | вне объёма (не видео; не грузим в `content`) |

### 6.2. Content Status → `content.status` / `series_details.series_status` (`ContentStatus`)
Текущий enum TMDB-формный и без HIATUS (§2.5). Предлагаемый **канонический набор**
(переиспользуем существующие коды где можно):

```
ANNOUNCED / PLANNED, IN_PRODUCTION, RELEASING (ONGOING), COMPLETED (ENDED/RELEASED), HIATUS, CANCELLED, UNKNOWN
```

Маппинг:

```
AniList FINISHED          -> COMPLETED
AniList RELEASING         -> RELEASING
AniList NOT_YET_RELEASED  -> ANNOUNCED
AniList HIATUS            -> HIATUS        (НОВОЕ значение)
AniList CANCELLED         -> CANCELLED

TMDB Rumored              -> ANNOUNCED
TMDB Planned              -> ANNOUNCED
TMDB In Production        -> IN_PRODUCTION
TMDB Post Production      -> IN_PRODUCTION
TMDB Released             -> COMPLETED
TMDB Canceled             -> CANCELLED
TMDB Returning Series     -> RELEASING
TMDB Ended                -> COMPLETED
TMDB Pilot                -> IN_PRODUCTION
```

> Решение требуется: либо **канонизируем** `ContentStatus` до 6–7 значений (таблица
> выше), либо оставляем текущие TMDB-значения и **добавляем** отсутствующие
> AniList-переходы (HIATUS + переименования). Сужу по §22: canonical_status отдельный,
> provider_status можно сохранять рядом. Вопрос Q2.

### 6.3. Anime Format → `anime_details.format` (AniList-only, TMDB → NULL)
Значения (подмножество `MediaFormat` для ANIME): `TV, TV_SHORT, MOVIE, SPECIAL, OVA,
ONA, MUSIC`. Хранить каноническим кодом (или стабильной строкой). Прямых аналогов у
TMDB нет → для не-anime контента `NULL` (правило §39: NULL, не выдумывать).

### 6.4. Source Material → `anime_details.source` (AniList-only)
Значения `MediaSource`: `ORIGINAL, MANGA, LIGHT_NOVEL, VISUAL_NOVEL, VIDEO_GAME, OTHER,
NOVEL, DOUJINSHI, ANIME, WEB_NOVEL, LIVE_ACTION, GAME, COMIC, MULTIMEDIA_PROJECT,
PICTURE_BOOK`. Не путать с провайдером данных `source=TMDB/ANILIST` (§24). Версии API
(Version 2/3 only) учитываем, но храним как есть.

### 6.5. Season → `anime_details.season` + `season_year` (AniList-only)
`WINTER, SPRING, SUMMER, FALL` + `season_year SMALLINT`. TMDB-аналога нет → NULL.

### 6.6. Relation Type → `content_relations.relation_type` (сущ. §26/§27)
Канонический набор из `MediaRelation` (+ направление; парные inverse храним логически):

```
ADAPTATION, PREQUEL, SEQUEL, PARENT, SIDE_STORY, CHARACTER, SUMMARY,
ALTERNATIVE, SPIN_OFF, COMPILATION, CONTAINS, SAME_UNIVERSE, OTHER, SOURCE
```

| AniList | canonical relation | комментарий |
|---|---|---|
| PREQUEL / SEQUEL | PREQUEL / SEQUEL | направленные, inverse пара |
| ADAPTATION | ADAPTATION | источник↔адаптация |
| SPIN_OFF / PARENT / SIDE_STORY | как есть | |
| SUMMARY / ALTERNATIVE / COMPILATION / CONTAINS / SAME_UNIVERSE | как есть | |
| SOURCE | SOURCE | версия 2 only |

TMDB: прямого эквивалента почти нет (есть `belongs_to_collection`/franchise) →
`relation_type = OTHER`/NULL и/или отдельная связь через collections (§28: не
утверждаем TMDB X = AniList X автоматически).

### 6.7. Character Role → `content_persons.role` (новая колонка, §6.7)
Канонический набор из `characterRoles`: `MAIN, SUPPORTING, BACKGROUND` (+ UNKNOWN/NULL).

```
AniList role MAIN/SUPPORTING/BACKGROUND -> content_persons.role
TMDB cast/crew                           -> role = NULL (не выводить из order, §29–31)
```

---

## 7. Предлагаемые изменения схемы (проект DDL, не финальная миграция)

### 7.1. genres — привести схему в соответствие (Путь 1 сейчас)
```sql
ALTER TABLE content_service.genres
    ADD COLUMN IF NOT EXISTS external_id BIGINT,
    ADD COLUMN IF NOT EXISTS source SMALLINT;
CREATE UNIQUE INDEX IF NOT EXISTS uk_genres_external_source
    ON content_service.genres(external_id, source) WHERE external_id IS NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS uk_genres_name_source
    ON content_service.genres(((translations->>'en-US')), source) WHERE external_id IS NULL;
```

### 7.2. tags — metadata (минимальный шаг)
```sql
ALTER TABLE content_service.tags
    ADD COLUMN IF NOT EXISTS description TEXT,
    ADD COLUMN IF NOT EXISTS category VARCHAR(100);
-- решение по isAdult/is_spoiler и слою content_tags — Q3/Q4
```

### 7.3. external_sources — новая таблица (§14)
```sql
CREATE TABLE IF NOT EXISTS content_service.external_sources (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    external_id BIGINT,
    source SMALLINT NOT NULL,           -- TMDB/ANILIST (кто дал список)
    code VARCHAR(100) NOT NULL,         -- машинный слаг
    name VARCHAR(200) NOT NULL,
    link_type SMALLINT,                 -- INFO/STREAMING/SOCIAL/UNKNOWN
    icon_url TEXT,
    url_base TEXT,                       -- сырое url «как есть»
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    CONSTRAINT uk_external_sources_ext UNIQUE (external_id, source)
);
```
`content_external_links` (§15, per-content) — отдельный этап.

### 7.4. anime_details — НОВАЯ таблица (согласовать с record `AnimeDetails`, §2.5)
Таблица для anime-специфичного, что не подходит фильмам/сериалам. Ядро по §6.3–6.5:

```sql
CREATE TABLE IF NOT EXISTS content_service.anime_details (
    content_id BIGINT PRIMARY KEY,
    format SMALLINT,            -- MediaFormat (TV/OVA/ONA/...), NULL для не-anime
    source SMALLINT,            -- MediaSource (MANGA/LIGHT_NOVEL/...), NULL для не-anime
    season SMALLINT,            -- MediaSeason (WINTER/SPRING/SUMMER/FALL)
    season_year SMALLINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    CONSTRAINT fk_anime_details_content FOREIGN KEY (content_id)
        REFERENCES content_service.content(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_anime_details_season
    ON content_service.anime_details(season, season_year);
```

В record `AnimeDetails` есть и `episodes, duration, startDate, endDate, trailerId,
trailerSite, averageScore, popularity`. По каноническому документу §5 их лучше **не**
нести в anime-таблицу: `episodes/duration/dates` — общие (`series_details`/
`movie_details`), `averageScore/popularity` — `content_statistics`, `trailer*` — общее
поле/отдельная таблица. **Предлагаю** `anime_details` держать lean (только §6.3–6.5),
а спорные поля разместить по назначению — вопрос Q5 (либо синхронизировать record под
lean-таблицу).

> Naming: канонический документ зовёт это `anime_metadata`, но в БД уже есть
> `movie_details`/`series_details` → **`anime_details`** консистентнее. Принимаем
> `anime_details` (superset над §5 документа).

### 7.5. content_relations — новая таблица (§26)
```sql
CREATE TABLE IF NOT EXISTS content_service.content_relations (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    from_content_id BIGINT NOT NULL,
    to_content_id BIGINT NOT NULL,
    relation_type SMALLINT NOT NULL,     -- §6.6
    source SMALLINT,                     -- провайдер, давший связь
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_cr_from FOREIGN KEY (from_content_id) REFERENCES content_service.content(id),
    CONSTRAINT fk_cr_to FOREIGN KEY (to_content_id) REFERENCES content_service.content(id),
    CONSTRAINT uk_content_relation UNIQUE (from_content_id, to_content_id, relation_type)
);
```

### 7.6. content_persons — колонка role (§6.7)
```sql
ALTER TABLE content_service.content_persons
    ADD COLUMN IF NOT EXISTS role SMALLINT;  -- MAIN/SUPPORTING/BACKGROUND, NULL для TMDB
```

---

## 8. Объём static-загрузки (MVP «перед пайплайном»)

| Источник | Данные → таблица | Ключ идемпотентности |
|----------|------------------|----------------------|
| TMDB | genres → `genres` (source=TMDB, external_id) | `(external_id, source)` |
| TMDB | jobs → `careers` | `(type, translations->>'en-US')` |
| TMDB | countries → `countries` | `iso_3166_1` |
| TMDB | languages → `languages` | `iso_639_1` |
| **AniList** | genres → `genres` (source=ANILIST, external_id NULL) | `((translations->>'en-US'), source)` |
| **AniList** | tags → `tags` (source=ANILIST, external_id) | `(external_id, source)` |
| **AniList** | externalLinkSources → `external_sources` | `(external_id, source)` |
| — | enum'ы (status/format/source/season/relations/roles) → кодовые enum'ы §6 + поля `content`/`anime_details`/`content_relations`/`content_persons` при этапе контента | — |

Порядок: static-load — **до** первого контента, **idempotent** (повтор = upsert).
`anime_details`/`content_relations`/`content_external_links` наполняются на этапе
контента, а не static-load.

---

## 9. Открытые вопросы (для внесения правок)

- **Q1. Модель провайдер-идентичности** — Путь 1 временно → Путь 2 по документу, или
  сразу Путь 2? (§5)
- **Q2. Content Status** — канонизируем `ContentStatus` до 6–7 значений (§6.2) или
  дополняем текущий TMDB-enum (добавляем HIATUS + AniList-переходы)? Храним ли
  `provider_status` рядом (§22)?
- **Q3. Теги** — храним `description`/`category`/`isAdult`/`isGeneralSpoiler`? Взрослые и
  spoiler-теги фильтруем при загрузке или грузим все с пометкой?
- **Q4. Tags-слой** — остаёмся на provider-scoped `tags` или разводим по §8 (canonical +
  `content_tags.source/external_tag_id`)?
- **Q5. `anime_details` состав** — lean (format/source/season/season_year) с
  раскладыванием остальных полей record по `series_details`/`movie_details`/
  `content_statistics`, или храним всё в `anime_details`? Как синхронизируем record
  `AnimeDetails` с таблицей?
- **Q6. Коды enum'ов** — `format/source/season/relation/role` храним `SMALLINT`-кодами
  (конвенция проекта) или стабильными строками (VARCHAR как в §5 документа)?
- **Q7. Relation/Role** — подтверждаем: TMDB role=NULL (не выводим из order), TMDB
  relations → OTHER/collections? Нужны ли inverse-пары (PREQUEL↔SEQUEL) на уровне БД?
- **Q8. TMDB keywords / countries / `countryCodes`=null** — keywords только per-content;
  страны из TMDB + ISO-кодов media?

---

## 10. Что **не** делаем на этом этапе

- Не пишем код загрузки и миграции (только план).
- Не создаём `content_external_links` / `content_relations` / `anime_details` как
  static-load (это этап контента; таблицы проектируем здесь).
- Не заводим dictionary-таблицы под enum-справочники (значения — кодовые enum'ы §6).
- Не схлопываем жанры/теги по имени между провайдерами без явного правила (§37).
