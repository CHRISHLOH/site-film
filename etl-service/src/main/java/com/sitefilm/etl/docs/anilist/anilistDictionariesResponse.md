# AniList Static Data — сокращённый пример ответа GraphQL

## Назначение

Документ показывает структуру ответа на GraphQL-запрос статических и справочных данных AniList.

Для больших массивов данные намеренно сокращены:

* `tags` — фактически 428 элементов;
* `externalLinkSources` — фактически 215 элементов.

Сокращение не меняет структуру объектов. Для больших массивов показаны первые и последние элементы.

---

# Response

```json
{
  "data": {

    "genres": [
      "Action",
      "Adventure",
      "Comedy",
      "Drama",
      "Ecchi",
      "Fantasy",
      "Hentai",
      "Horror",
      "Mahou Shoujo",
      "Mecha",
      "Music",
      "Mystery",
      "Psychological",
      "Romance",
      "Sci-Fi",
      "Slice of Life",
      "Sports",
      "Supernatural",
      "Thriller"
    ],

    "tags": [
      {
        "id": 206,
        "name": "4-koma",
        "description": "A manga in the 'yonkoma' format, which consists of four equal-sized panels arranged in a vertical strip.",
        "category": "Technical",
        "isGeneralSpoiler": false,
        "isAdult": false
      },
      {
        "id": 710,
        "name": "Achromatic",
        "description": "Contains animation that is primarily done in black and white.",
        "category": "Technical",
        "isGeneralSpoiler": false,
        "isAdult": false
      },

      "... 426 more tag objects ...",

      {
        "id": 1446,
        "name": "Zoophilia",
        "description": "Features a character who has a sexual attraction for non-human animals.",
        "category": "Sexual Content",
        "isGeneralSpoiler": false,
        "isAdult": true
      }
    ],

    "externalLinkSources": [
      {
        "id": 28,
        "site": "Adult Swim",
        "type": "STREAMING",
        "url": "adultswim",
        "language": null,
        "color": "#000000",
        "icon": "https://s4.anilist.co/file/anilistcdn/link/icon/28-W1L8AHW0O4xE.png"
      },
      {
        "id": 99,
        "site": "AlphaPolis",
        "type": "STREAMING",
        "url": "alphapolis.co.jp",
        "language": "Japanese",
        "color": "#FFFFFF",
        "icon": "https://s4.anilist.co/file/anilistcdn/link/icon/99-yg4d23d4Dn2A.png"
      },

      "... 211 more external link source objects ...",

      {
        "id": 130,
        "site": "iQIYI",
        "type": "STREAMING",
        "url": "iqiyi.com",
        "language": "Chinese",
        "color": "#00CC36",
        "icon": "https://s4.anilist.co/file/anilistcdn/link/icon/122-EPBJ2E0oPt5C.png"
      }
    ],

    "mediaTypes": {
      "enumValues": [
        {
          "name": "ANIME",
          "description": "Japanese Anime"
        },
        {
          "name": "MANGA",
          "description": "Asian comic"
        }
      ]
    },

    "mediaFormats": {
      "enumValues": [
        {
          "name": "TV",
          "description": "Anime broadcast on television"
        },
        {
          "name": "TV_SHORT",
          "description": "Anime which are under 15 minutes in length and broadcast on television"
        },
        {
          "name": "MOVIE",
          "description": "Anime movies with a theatrical release"
        },
        {
          "name": "SPECIAL",
          "description": "Special episodes that have been included in DVD/Blu-ray releases, picture dramas, pilots, etc"
        },
        {
          "name": "OVA",
          "description": "(Original Video Animation) Anime that have been released directly on DVD/Blu-ray without originally going through a theatrical release or television broadcast"
        },
        {
          "name": "ONA",
          "description": "(Original Net Animation) Anime that have been originally released online or are only available through streaming services."
        },
        {
          "name": "MUSIC",
          "description": "Short anime released as a music video"
        },
        {
          "name": "MANGA",
          "description": "Professionally published manga with more than one chapter"
        },
        {
          "name": "NOVEL",
          "description": "Written books released as a series of light novels"
        },
        {
          "name": "ONE_SHOT",
          "description": "Manga with just one chapter"
        }
      ]
    },

    "mediaStatuses": {
      "enumValues": [
        {
          "name": "FINISHED",
          "description": "Has completed and is no longer being released"
        },
        {
          "name": "RELEASING",
          "description": "Currently releasing"
        },
        {
          "name": "NOT_YET_RELEASED",
          "description": "To be released at a later date"
        },
        {
          "name": "CANCELLED",
          "description": "Ended before the work could be finished"
        },
        {
          "name": "HIATUS",
          "description": "Version 2 only. Is currently paused from releasing and will resume at a later date"
        }
      ]
    },

    "mediaSeasons": {
      "enumValues": [
        {
          "name": "WINTER",
          "description": "Predominantly started airing between January and March"
        },
        {
          "name": "SPRING",
          "description": "Predominantly started airing between April and June"
        },
        {
          "name": "SUMMER",
          "description": "Predominantly started airing between July and September"
        },
        {
          "name": "FALL",
          "description": "Predominantly started airing between October and November"
        }
      ]
    },

    "mediaSources": {
      "enumValues": [
        {
          "name": "ORIGINAL",
          "description": "An original production not based of another work"
        },
        {
          "name": "MANGA",
          "description": "Asian comic book"
        },
        {
          "name": "LIGHT_NOVEL",
          "description": "Written work published in volumes"
        },
        {
          "name": "VISUAL_NOVEL",
          "description": "Video game driven primary by text and narrative"
        },
        {
          "name": "VIDEO_GAME",
          "description": "Video game"
        },
        {
          "name": "OTHER",
          "description": "Other"
        },
        {
          "name": "NOVEL",
          "description": "Version 2+ only. Written works not published in volumes"
        },
        {
          "name": "DOUJINSHI",
          "description": "Version 2+ only. Self-published works"
        },
        {
          "name": "ANIME",
          "description": "Version 2+ only. Japanese Anime"
        },
        {
          "name": "WEB_NOVEL",
          "description": "Version 3 only. Written works published online"
        },
        {
          "name": "LIVE_ACTION",
          "description": "Version 3 only. Live action media such as movies or TV show"
        },
        {
          "name": "GAME",
          "description": "Version 3 only. Games excluding video games"
        },
        {
          "name": "COMIC",
          "description": "Version 3 only. Comics excluding manga"
        },
        {
          "name": "MULTIMEDIA_PROJECT",
          "description": "Version 3 only. Multimedia project"
        },
        {
          "name": "PICTURE_BOOK",
          "description": "Version 3 only. Picture book"
        }
      ]
    },

    "mediaRelations": {
      "enumValues": [
        {
          "name": "ADAPTATION",
          "description": "An adaption of this media into a different format"
        },
        {
          "name": "PREQUEL",
          "description": "Released before the relation"
        },
        {
          "name": "SEQUEL",
          "description": "Released after the relation"
        },
        {
          "name": "PARENT",
          "description": "The media a side story is from"
        },
        {
          "name": "SIDE_STORY",
          "description": "A side story of the parent media"
        },
        {
          "name": "CHARACTER",
          "description": "Shares at least 1 character"
        },
        {
          "name": "SUMMARY",
          "description": "A shortened and summarized version"
        },
        {
          "name": "ALTERNATIVE",
          "description": "An alternative version of the same media"
        },
        {
          "name": "SPIN_OFF",
          "description": "An alternative version of the media with a different primary focus"
        },
        {
          "name": "OTHER",
          "description": "Other"
        },
        {
          "name": "SOURCE",
          "description": "Version 2 only. The source material the media was adapted from"
        },
        {
          "name": "COMPILATION",
          "description": "Version 2 only."
        },
        {
          "name": "CONTAINS",
          "description": "Version 2 only."
        },
        {
          "name": "SAME_UNIVERSE",
          "description": "Version 3 only. The media is set in the same universe as another media"
        }
      ]
    },

    "characterRoles": {
      "enumValues": [
        {
          "name": "MAIN",
          "description": "A primary character role in the media"
        },
        {
          "name": "SUPPORTING",
          "description": "A supporting character role in the media"
        },
        {
          "name": "BACKGROUND",
          "description": "A background character in the media"
        }
      ]
    },

    "countryCodes": {
      "enumValues": null
    }
  }
}
```

---

# 1. `genres`

Количество элементов в фактическом ответе:

```text
19
```

Это простой массив строк:

```json
"genres": [
  "Action",
  "Adventure",
  "...",
  "Thriller"
]
```

В отличие от `tags`, здесь нет объектов с ID и дополнительными metadata.

---

# 2. `tags`

Фактический размер:

```text
428
```

Структура одного элемента:

```json
{
  "id": 206,
  "name": "4-koma",
  "description": "...",
  "category": "Technical",
  "isGeneralSpoiler": false,
  "isAdult": false
}
```

Поля:

```text
id                  integer
name                string
description         string
category            string
isGeneralSpoiler    boolean
isAdult             boolean
```

В массиве присутствуют разные категории, например:

```text
Technical
Theme-Time
Theme-Game-Sport
Theme-Arts
Theme-Fantasy
Theme-Other
Cast-Traits
Cast-Main Cast
Setting-Universe
Setting-Scene
Sexual Content
...
```

Также присутствует `isAdult`, поэтому при ETL нельзя просто рассматривать все tags как обычные публичные теги.

---

# 3. `externalLinkSources`

Фактический размер:

```text
215
```

Структура одного элемента:

```json
{
  "id": 28,
  "site": "Adult Swim",
  "type": "STREAMING",
  "url": "adultswim",
  "language": null,
  "color": "#000000",
  "icon": "https://..."
}
```

Поля:

```text
id          integer
site        string
type        string
url         string
language    string | null
color       string
icon        string
```

Важно: `url` не гарантированно является полноценным URL.

Например, фактический ответ содержит:

```text
"adultswim"
"alphapolis.co.jp"
"iqiyi.com"
```

Поэтому ETL должен сохранять исходное значение без ручного исправления.

---

# 4. `mediaTypes`

Фактические значения:

```text
ANIME
MANGA
```

Структура:

```json
{
  "enumValues": [
    {
      "name": "ANIME",
      "description": "Japanese Anime"
    },
    {
      "name": "MANGA",
      "description": "Asian comic"
    }
  ]
}
```

Для текущего `content-service` это не должно напрямую становиться:

```text
content_type = ANIME
```

или:

```text
content_type = MANGA
```

`MediaType` является типом media в модели AniList.

---

# 5. `mediaFormats`

Фактические значения:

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

Каждый enum содержит:

```text
name
description
```

Для anime:

```text
TV
TV_SHORT
MOVIE
SPECIAL
OVA
ONA
MUSIC
```

представляют формат выпуска.

Важно:

```text
MediaFormat != ContentType
```

Например:

```text
MediaType = ANIME
MediaFormat = TV
```

должно быть преобразовано в canonical:

```text
content_type = SERIES
```

а `TV` сохранить как anime-specific format.

---

# 6. `mediaStatuses`

Фактические значения:

```text
FINISHED
RELEASING
NOT_YET_RELEASED
CANCELLED
HIATUS
```

Структура:

```json
{
  "name": "RELEASING",
  "description": "Currently releasing"
}
```

Используется для mapping AniList status → canonical content status.

---

# 7. `mediaSeasons`

Фактические значения:

```text
WINTER
SPRING
SUMMER
FALL
```

Это anime-specific metadata.

Рекомендуемое хранение:

```text
anime_metadata.season
anime_metadata.season_year
```

---

# 8. `mediaSources`

Фактические значения:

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
WEB_NOVEL
LIVE_ACTION
GAME
COMIC
MULTIMEDIA_PROJECT
PICTURE_BOOK
```

Важно учитывать версии API, так как в descriptions присутствуют значения:

```text
Version 2 only
Version 2+ only
Version 3 only
```

Это означает, что часть значений относится к определённой версии AniList API.

Для текущей модели проекта это anime-specific source material:

```text
anime_metadata.source
```

Не смешивать с:

```text
source = TMDB
source = ANILIST
source = IMDB
```

потому что это разные понятия.

---

# 9. `mediaRelations`

Фактические значения:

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

Эти значения предназначены для связей между media.

В canonical backend их следует преобразовывать в:

```text
content_relations
```

Пример:

```text
content A
   |
   +-- SEQUEL --> content B
```

---

# 10. `characterRoles`

Фактические значения:

```text
MAIN
SUPPORTING
BACKGROUND
```

Их следует использовать в связи:

```text
content_persons.role
```

Но значение является AniList-specific.

Не следует автоматически преобразовывать порядок актёров TMDB в:

```text
MAIN
SUPPORTING
BACKGROUND
```

без отдельной business rule.

---

# 11. `countryCodes`

Фактический результат:

```json
"countryCodes": {
  "enumValues": null
}
```

В текущем static-data response список значений отсутствует.

Следовательно:

```text
countryCodes
```

не следует считать доступным static dictionary через этот запрос.

Для canonical модели использовать существующий справочник:

```text
countries
```

и ISO country codes, которые приходят непосредственно из media data.

---

# 12. Сводная структура ответа

```text
data
│
├── genres
│     └── string[]
│
├── tags
│     └── Tag[]
│
├── externalLinkSources
│     └── ExternalLinkSource[]
│
├── mediaTypes
│     └── enum values
│
├── mediaFormats
│     └── enum values
│
├── mediaStatuses
│     └── enum values
│
├── mediaSeasons
│     └── enum values
│
├── mediaSources
│     └── enum values
│
├── mediaRelations
│     └── enum values
│
├── characterRoles
│     └── enum values
│
└── countryCodes
      └── null
```

---

# 13. Размеры массивов

На момент получения данного ответа:

```text
genres                 = 19
tags                   = 428
externalLinkSources    = 215
mediaTypes             = 2
mediaFormats           = 10
mediaStatuses          = 5
mediaSeasons           = 4
mediaSources           = 15
mediaRelations         = 14
characterRoles         = 3
countryCodes           = null
```

Эти количества относятся именно к предоставленному ответу и не должны восприниматься как вечные константы API.

---

# 14. Правила для ETL Agent

AI Agent должен воспринимать ответ как набор справочных данных:

```text
genres
tags
externalLinkSources
enum definitions
```

Большие массивы (`tags`, `externalLinkSources`) должны загружаться полностью при реальном ETL.

Сокращённый JSON выше предназначен только для документации и понимания структуры.

Нельзя использовать:

```text
"... 426 more tag objects ..."
"... 211 more external link source objects ..."
```

в реальном payload или persistence logic.

Реальный ETL должен обрабатывать каждый элемент исходного массива.

Также нельзя считать количество элементов фиксированным. Оно может измениться при изменении данных AniList.
