# TMDB ↔ AniList: каноническая модель данных для content-service

## 1. Цель документа

Этот документ определяет правила преобразования данных из внешних источников **TMDB** и **AniList** в единую каноническую модель `content-service`.

Основная задача:

* поддержать одновременно TMDB и AniList;
* не создавать отдельные таблицы типа `tmdb_*` и `anilist_*` для одинаковых сущностей;
* сохранять оригинальные идентификаторы внешних источников;
* иметь единый формат для данных, которыми будет пользоваться основной backend;
* не терять provider-specific информацию;
* не считать данные TMDB и AniList автоматически идентичными только потому, что у них одинаковое название;
* позволить в дальнейшем добавить IMDb и другие источники без перестройки основной модели.

---

# 2. Главный архитектурный принцип

`content-service` должен иметь **canonical domain model**, а ETL должен выполнять преобразование:

```text
TMDB --------------------\
                          \
                           -> ETL -> Canonical Model -> PostgreSQL
                          /
AniList ----------------/
```

Нельзя строить модель непосредственно вокруг структуры API одного provider.

Неправильный подход:

```text
tmdb_movie_details
tmdb_keywords
tmdb_genres
anilist_media
anilist_tags
anilist_relations
```

Правильный подход:

```text
content
movie_details
series_details
anime_metadata

genres
tags
countries
languages
persons
careers

content_genres
content_tags
content_countries
content_persons
content_relations

external_sources
content_external_links
```

Provider должен быть атрибутом связи или отдельного mapping-слоя, а не фундаментом доменной модели.

---

# 3. Классификация данных

Все данные TMDB/AniList необходимо разделить на три категории.

## 3.1. Полностью унифицируемые данные

Смысл сущности одинаковый у обоих provider:

```text
genres
countries
tags / keywords
persons
```

Эти сущности должны иметь одну canonical domain model.

---

## 3.2. Унифицируемые через mapping

Сущность существует у обоих provider, но значения или семантика различаются:

```text
status
format
relations
external sources
character roles
```

Для них нужен canonical enum/model и provider-specific mapping.

---

## 3.3. Provider-specific данные

Данные существуют только у конкретного provider или имеют смысл только в контексте конкретной системы:

```text
AniList:
    season
    seasonYear
    source
    tag.category
    tag.rank
    tag.isMediaSpoiler

TMDB:
    provider-specific keyword information
    provider-specific TV type
    и другие поля, для которых нет canonical аналога
```

Такие данные не должны искусственно попадать в общие таблицы.

---

# 4. Content Type

## 4.1. Не использовать AniList `MediaType` напрямую как `content_type`

AniList:

```text
ANIME
MANGA
```

В нашем `content-service` базовый тип контента:

```text
MOVIE
SERIES
```

AniList `ANIME` — это не аналог `MOVIE` или `SERIES`.

Например:

```text
AniList:
type = ANIME
format = MOVIE
```

должно преобразовываться в:

```text
content.content_type = MOVIE
```

и:

```text
anime_metadata.format = MOVIE
```

А:

```text
AniList:
type = ANIME
format = TV
```

должно преобразовываться в:

```text
content.content_type = SERIES
```

и:

```text
anime_metadata.format = TV
```

## 4.2. Правило

`content_type` определяет фундаментальный тип контента:

```text
MOVIE
SERIES
```

Anime является не третьим фундаментальным типом, а дополнительной характеристикой контента.

---

# 5. Anime Metadata

Использовать отдельную таблицу:

```sql
CREATE TABLE content_service.anime_metadata (
    content_id BIGINT PRIMARY KEY,
    format VARCHAR(20),
    source VARCHAR(30),
    season VARCHAR(20),
    season_year SMALLINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),

    CONSTRAINT fk_anime_metadata_content
        FOREIGN KEY (content_id)
        REFERENCES content_service.content(id)
        ON DELETE CASCADE
);
```

Назначение таблицы — хранить только **anime-specific metadata**.

Не помещать сюда:

```text
episodes
duration
start_date
end_date
average_score
popularity
trailer
```

Эти поля имеют либо общий смысл, либо provider-specific природу и должны обрабатываться отдельно.

---

# 6. Genres

## 6.1. Сопоставление

AniList:

```text
GenreCollection
Media.genres
```

TMDB:

```text
Movie genres
TV genres
```

Семантически это одна сущность:

```text
GENRE
```

## 6.2. Canonical model

Основная таблица:

```text
genres
-------
id
name
translations
```

Связь:

```text
content_genres
--------------
content_id
genre_id
source
external_id
```

## 6.3. Важное правило

Не считать автоматически:

```text
AniList Action == TMDB Action
```

Только потому, что `name` одинаковое.

Provider entities разные.

Например:

```text
Canonical:
    Action

AniList:
    external_id = ...
    name = Action

TMDB:
    external_id = 28
    name = Action
```

Можно создать canonical mapping:

```text
canonical genre
    |
    +-- AniList genre
    |
    +-- TMDB genre
```

Но сопоставление должно выполняться отдельным mapping-процессом, а не происходить автоматически по строке имени.

---

# 7. Tags / Keywords

## 7.1. Это одна canonical сущность

AniList использует:

```text
MediaTag
```

TMDB использует:

```text
Keywords
```

Для canonical domain model они должны рассматриваться как одна концепция:

```text
TAG
```

Пример AniList:

```text
id
name
description
category
rank
isMediaSpoiler
```

Пример TMDB:

```text
id
name
```

TMDB Keywords не имеют всех полей AniList.

---

# 8. Canonical tags model

Основная таблица:

```text
tags
----
id
name
description
category
```

Связь:

```text
content_tags
------------
content_id
tag_id
source
external_tag_id
rank
is_spoiler
```

При этом:

```text
rank
is_spoiler
category
description
```

могут быть `NULL`.

Это необходимо, потому что TMDB не обязан предоставлять те же metadata, что AniList.

---

# 9. Пример TAG mapping

AniList:

```text
id = 123
name = Vampire
category = THEME
rank = 80
isMediaSpoiler = false
```

TMDB:

```text
id = 456
name = vampire
```

В canonical model:

```text
tags

id = 1
name = Vampire
```

Однако нельзя автоматически решать, что:

```text
AniList #123 == TMDB #456
```

только на основании имени.

Provider entities должны сохранять свои исходные IDs:

```text
AniList:
    source = ANILIST
    external_tag_id = 123

TMDB:
    source = TMDB
    external_tag_id = 456
```

Canonical matching — отдельный процесс.

---

# 10. Почему Keywords нельзя называть `keywords` внутри domain model

На уровне API TMDB правильно называть сущность `keywords`.

Но canonical модель должна быть provider-independent.

Поэтому:

```text
TMDB Keywords
AniList Tags
```

→

```text
Canonical Tags
```

Названия provider DTO могут оставаться:

```text
TmdbKeywordDto
AniListTagDto
```

но domain entity:

```text
Tag
```

---

# 11. Countries

AniList использует:

```text
Media.countryOfOrigin
```

Значение представлено в формате ISO 3166-1 alpha-2.

TMDB также использует ISO country codes.

Поэтому страны полностью унифицируются.

Уже существующая таблица:

```text
countries
---------
id
code
translations
```

должна использоваться как canonical dictionary.

Примеры:

```text
JP
US
KR
CN
DE
FR
```

Если AniList возвращает:

```text
countryOfOrigin = JP
```

и TMDB возвращает:

```text
JP
```

оба значения должны ссылаться на одну canonical country:

```text
countries.code = JP
```

Не создавать:

```text
anilist_countries
tmdb_countries
```

---

# 12. CountryCode из GraphQL introspection

AniList `CountryCode` не должен считаться отдельным provider dictionary.

Если GraphQL introspection возвращает:

```json
"countryCodes": {
    "enumValues": null
}
```

это не означает, что AniList не поддерживает страны.

Для domain model достаточно того, что:

```text
Media.countryOfOrigin
```

использует ISO country code.

ETL должен работать с ISO-кодом.

---

# 13. External Link Sources

AniList предоставляет:

```text
ExternalLinkSourceCollection
```

Эта сущность описывает внешние ресурсы/источники ссылок.

В AniList у external link могут присутствовать:

```text
id
url
site
type
language
color
icon
notes
isDisabled
```

Это не следует смешивать с обычным `content`.

---

# 14. Canonical External Sources

Использовать:

```text
external_sources
----------------
id
code
name
```

Примеры:

```text
IMDB
MYANIMELIST
CRUNCHYROLL
NETFLIX
OFFICIAL_SITE
```

Однако provider-specific source definition должна сохраняться отдельно, если это необходимо для ETL.

---

# 15. Content External Links

Предлагаемая модель:

```text
content_external_links
----------------------
id
content_id
external_source_id
external_id
url
type
language
```

Поля, которых provider не предоставляет, должны быть `NULL`.

---

# 16. Почему нельзя напрямую унифицировать AniList ExternalLink и TMDB External IDs

AniList:

```text
MediaExternalLink
```

и TMDB:

```text
external IDs
```

имеют различную семантику.

Поэтому необходимо унифицировать их через более общий concept:

```text
External Link / External Reference
```

а не пытаться создать одинаковый DTO/структуру для API response.

---

# 17. Media Format

AniList:

```text
TV
TV_SHORT
MOVIE
SPECIAL
OVA
ONA
MUSIC
MANGA
NOVEL
ONE_SHOT
```

TMDB не имеет эквивалентного полного набора.

TMDB в основном разделяет:

```text
Movie
TV
```

Поэтому `MediaFormat` не должен становиться основным `content_type`.

---

# 18. Canonical Content Type

Основной тип:

```text
MOVIE
SERIES
```

Определяется по domain semantics.

Пример:

```text
AniList:
type = ANIME
format = TV
```

→

```text
content_type = SERIES
```

Пример:

```text
AniList:
type = ANIME
format = MOVIE
```

→

```text
content_type = MOVIE
```

---

# 19. Anime Format

Если необходим полный AniList format, он может храниться в:

```text
anime_metadata.format
```

Примеры:

```text
TV
TV_SHORT
MOVIE
SPECIAL
OVA
ONA
MUSIC
```

Не нужно пытаться заставить TMDB заполнять эти значения, если TMDB соответствующего значения не предоставил.

---

# 20. Media Status

AniList:

```text
FINISHED
RELEASING
NOT_YET_RELEASED
CANCELLED
HIATUS
```

TMDB использует собственные status values.

Например для TV:

```text
Returning Series
Planned
In Production
Ended
Canceled
Pilot
```

Поэтому provider enum нельзя напрямую использовать в domain.

---

# 21. Canonical Status

Можно определить собственный набор:

```text
ANNOUNCED
ONGOING
ENDED
CANCELLED
HIATUS
```

При необходимости:

```text
IN_PRODUCTION
```

Пример mapping:

```text
AniList FINISHED
    ->
ENDED

AniList RELEASING
    ->
ONGOING

AniList NOT_YET_RELEASED
    ->
ANNOUNCED

AniList CANCELLED
    ->
CANCELLED

AniList HIATUS
    ->
HIATUS
```

TMDB:

```text
Ended
    ->
ENDED

Returning Series
    ->
ONGOING

Planned
    ->
ANNOUNCED

Canceled
    ->
CANCELLED
```

---

# 22. Provider Status

Исходный provider status желательно не терять.

Например:

```text
source = ANILIST
provider_status = RELEASING

canonical_status = ONGOING
```

или:

```text
source = TMDB
provider_status = Returning Series

canonical_status = ONGOING
```

Canonical status используется backend.

Provider status нужен для ETL/debugging/auditing.

---

# 23. Media Season

AniList:

```text
WINTER
SPRING
SUMMER
FALL
```

TMDB прямого аналога не предоставляет.

Поэтому это provider-specific anime metadata.

Хранить:

```text
anime_metadata.season
anime_metadata.season_year
```

Пример:

```text
season = SPRING
season_year = 2026
```

Не создавать общий `season` dictionary только ради этого поля.

---

# 24. Media Source

AniList предоставляет:

```text
ORIGINAL
MANGA
LIGHT_NOVEL
VISUAL_NOVEL
VIDEO_GAME
OTHER
NOVEL
DOUJINSHI
ANIME
```

Это означает источник/основу произведения.

TMDB прямого эквивалента не имеет.

Поэтому хранить:

```text
anime_metadata.source
```

Например:

```text
MANGA
LIGHT_NOVEL
ORIGINAL
```

Не пытаться использовать этот `source` как глобальный provider:

```text
TMDB
ANILIST
IMDB
```

Это разные понятия.

В системе есть два разных concepts:

```text
provider/source of data
```

и:

```text
source material of anime
```

Их нельзя смешивать.

---

# 25. Media Relations

AniList предоставляет:

```text
ADAPTATION
PREQUEL
SEQUEL
PARENT
SIDE_STORY
CHARACTER
SUMMARY
ALTERNATIVE
SPIN_OFF
OTHER
SOURCE
COMPILATION
CONTAINS
SAME_UNIVERSE
```

Эти связи должны стать частью canonical модели произведений.

---

# 26. Canonical Content Relations

Предлагаемая структура:

```text
content_relations
-----------------
id
from_content_id
to_content_id
relation_type
source
```

Пример:

```text
content A
    |
    +-- SEQUEL --> content B
```

---

# 27. Relation Type

Canonical relation types могут включать:

```text
ADAPTATION
PREQUEL
SEQUEL
PARENT
SIDE_STORY
CHARACTER
SUMMARY
ALTERNATIVE
SPIN_OFF
OTHER
SOURCE
COMPILATION
CONTAINS
SAME_UNIVERSE
```

Но canonical enum должен формироваться исходя из потребностей domain model.

Не нужно расширять enum только потому, что какой-либо provider содержит редкое значение, если оно не имеет смысла для домена.

---

# 28. TMDB Relations

TMDB не предоставляет полностью эквивалентный набор relation types AniList.

Поэтому нельзя делать автоматическое утверждение:

```text
TMDB X = AniList X
```

Для TMDB следует использовать только те relation types, которые реально подтверждаются соответствующим TMDB API.

Если точного canonical аналога нет:

```text
canonical relation = NULL
provider relation = <provider-specific value>
```

или relation вообще не импортируется как domain relation, если она не нужна бизнес-логике.

---

# 29. Character Role

AniList:

```text
MAIN
SUPPORTING
BACKGROUND
```

TMDB не предоставляет абсолютно такой же classification.

TMDB credits больше ориентированы на:

```text
person
character
order
cast
crew
job
department
```

Поэтому:

```text
MAIN
SUPPORTING
BACKGROUND
```

не следует вычислять для TMDB только на основании `order`.

---

# 30. Content Persons

Существующая модель:

```text
content_persons
---------------
content_id
person_id
career_id
character_name
role
source
```

может быть использована.

Для AniList:

```text
role = MAIN
role = SUPPORTING
role = BACKGROUND
```

Для TMDB:

```text
role = NULL
```

если TMDB не предоставляет эквивалент.

Если требуется сохранить TMDB ordering:

```text
cast_order
```

лучше иметь отдельное поле.

---

# 31. Не превращать provider-specific данные в fake canonical data

Пример неправильного подхода:

TMDB:

```text
cast order = 0
```

автоматически превращается в:

```text
role = MAIN
```

Это запрещено.

Причина:

```text
TMDB order != AniList character role
```

Если domain logic хочет вычислять такой статус — это должен быть отдельный derived field/algorithm, а не данные источника.

---

# 32. Summary Mapping Table

| AniList                        | TMDB                           | Canonical                              |
| ------------------------------ | ------------------------------ | -------------------------------------- |
| `GenreCollection`              | Movie/TV Genres                | `genres`                               |
| `Media.genres`                 | `genre_ids` / genres           | `content_genres`                       |
| `Media.tags`                   | Keywords                       | `tags`                                 |
| `MediaTagCollection`           | Keyword catalog/search         | `tags` / provider mapping              |
| `ExternalLinkSourceCollection` | External IDs / URLs            | `external_sources`                     |
| `MediaExternalLink`            | External IDs / links           | `content_external_links`               |
| `MediaType.ANIME`              | Movie/TV endpoint              | НЕ хранить напрямую как `content_type` |
| `MediaFormat.MOVIE`            | Movie                          | `content_type = MOVIE`                 |
| `MediaFormat.TV`               | TV                             | `content_type = SERIES`                |
| `MediaFormat.OVA`              | нет прямого аналога            | `anime_metadata.format`                |
| `MediaFormat.ONA`              | нет прямого аналога            | `anime_metadata.format`                |
| `MediaStatus`                  | TMDB status                    | canonical `status`                     |
| `MediaSeason`                  | нет аналога                    | `anime_metadata.season`                |
| `seasonYear`                   | нет прямого аналога            | `anime_metadata.season_year`           |
| `MediaSource`                  | нет прямого аналога            | `anime_metadata.source`                |
| `MediaRelation`                | частичное/другое представление | `content_relations`                    |
| `CharacterRole`                | нет полного аналога            | `content_persons.role`                 |
| `countryOfOrigin`              | production countries           | `countries` / `content_countries`      |

---

# 33. Итоговая модель

Canonical domain примерно такая:

```text
content
│
├── movie_details
│
├── series_details
│
├── anime_metadata
│
├── content_translations
│
├── content_genres ───────> genres
│
├── content_tags ─────────> tags
│
├── content_countries ────> countries
│
├── content_persons ──────> persons
│
├── content_relations ────> content
│
└── content_external_links
            │
            └──────────────> external_sources
```

---

# 34. Recommended conceptual database structure

## Common dictionaries

```text
countries
genres
tags
languages
careers
external_sources
```

## Content

```text
content
movie_details
series_details
anime_metadata
content_translations
```

## Relations

```text
content_genres
content_tags
content_countries
content_persons
content_relations
content_external_links
```

## Provider identification

Для provider-specific references:

```text
source
external_id
```

используются существующие поля/механизмы.

Например:

```text
content:
external_id = 12345
source = TMDB
```

и:

```text
content:
external_id = 98765
source = ANILIST
```

При этом canonical `content.id` остаётся внутренним ID системы.

---

# 35. Основное правило provider IDs

Никогда не использовать внешний ID как внутренний `content.id`.

Неправильно:

```text
content.id = tmdb movie id
```

Правильно:

```text
content.id = internal database id

content.external_id = TMDB id
content.source = TMDB
```

Для AniList аналогично:

```text
content.external_id = AniList id
content.source = ANILIST
```

Это позволяет одному canonical content иметь несколько provider references.

Например:

```text
content #100500

TMDB:
    external_id = 12345

ANILIST:
    external_id = 67890

IMDB:
    external_id = tt1234567
```

---

# 36. Provider Mapping

Необходимо разделять:

```text
provider entity
```

и:

```text
canonical entity
```

Пример:

```text
TMDB Keyword:
    id = 123
    name = vampire

AniList Tag:
    id = 999
    name = Vampire
```

Они могут быть:

```text
canonical tag = Vampire
```

но mapping должен быть явным.

В будущем можно иметь:

```text
provider_tag_mapping
---------------------
source
external_id
tag_id
```

или универсальный аналог.

---

# 37. Правило для одинаковых названий

Нельзя использовать:

```text
name
```

как единственный идентификатор сущности между provider.

Недопустимо:

```text
SELECT tag_id
FROM tags
WHERE lower(name) = lower(:name)
```

как единственный механизм deduplication.

Причины:

* разные provider могут использовать разные сущности;
* одинаковые названия могут иметь разную семантику;
* один provider может иметь более общую/узкую классификацию;
* локализация может отличаться;
* spelling/casing может отличаться.

Name matching может использоваться только как кандидат для последующего mapping.

---

# 38. ETL должен сохранять provider semantics

Pipeline:

```text
Provider DTO
    ↓
Provider Mapper
    ↓
Canonical Domain Model
    ↓
Persistence
```

Не:

```text
Provider DTO
    ↓
JPA Entity
```

Например:

```text
AniListTagDto
      ↓
AniListTagMapper
      ↓
Tag domain model + provider metadata
      ↓
TagPersistence
```

А для TMDB:

```text
TmdbKeywordDto
      ↓
TmdbKeywordMapper
      ↓
Tag domain model + provider metadata
      ↓
TagPersistence
```

---

# 39. Что делать с отсутствующими полями

Отсутствие поля у provider — это нормальная ситуация.

Например:

```text
AniList:
rank = 80

TMDB:
rank = null
```

Не нужно придумывать:

```text
rank = 0
```

или:

```text
rank = calculated value
```

если это не часть отдельной business rule.

Использовать:

```text
NULL
```

для отсутствующего provider data.

---

# 40. Что делать с provider-specific полями

Правило:

Если поле имеет очевидный domain-аналог:

```text
duration
episodes
release_date
country
genre
tag
person
```

→ использовать canonical model.

Если поле представляет специфику конкретного provider:

```text
AniList season
AniList source material
AniList tag rank
TMDB-specific metadata
```

→ хранить в provider-specific metadata или специализированной таблице.

Но не создавать отдельную большую таблицу для каждого provider.

---

# 41. Итоговые правила для AI Agent

AI Agent при реализации ETL обязан придерживаться следующих правил:

```text
1. Canonical model является source of truth для domain.
2. TMDB и AniList являются external providers.
3. Provider DTO не должны определять структуру domain model.
4. Не создавать tmdb_* / anilist_* таблицы для общих сущностей.
5. Сохранять external_id + source.
6. Genres объединяются концептуально в canonical genres.
7. AniList Tags и TMDB Keywords объединяются концептуально в canonical tags.
8. Countries используют canonical countries.
9. Anime не является отдельным базовым content_type.
10. Anime-specific fields хранятся в anime_metadata.
11. AniList MediaFormat не должен напрямую становиться content_type.
12. Provider status преобразуется в canonical status.
13. Provider relations преобразуются в canonical relations только при наличии корректного semantic mapping.
14. Не вычислять отсутствующие provider fields без явной business rule.
15. Не объединять provider entities только по name.
16. Provider-specific metadata должна сохраняться, если она нужна для ETL/domain.
17. Canonical model не должна терять возможность добавить новый provider.
```

---

# 42. Приоритет архитектурного решения

При конфликте между структурой API provider и canonical domain model приоритет имеет:

```text
Canonical Domain Model
        >
Provider Mapping
        >
Provider API Structure
```

То есть схема AniList или TMDB не должна диктовать архитектуру `content-service`.

ETL отвечает за преобразование:

```text
External Provider Model
            ↓
Provider Adapter
            ↓
Canonical Domain Model
            ↓
Persistence
```

Это позволяет впоследствии добавить:

```text
TMDB
AniList
IMDb
MAL
OMDb
и другие providers
```

без изменения фундаментальной модели `content-service`.
