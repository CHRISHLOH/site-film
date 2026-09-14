# AniList GraphQL API — запрос и структура ответа

## 1. Endpoint

**HTTP method:** `POST`

**Endpoint:**

`https://graphql.anilist.co`

---

## 2. GraphQL Query

Используется GraphQL-запрос для получения списка Anime, отсортированного по популярности и рейтингу:

```graphql
query ($page: Int, $perPage: Int) {
  Page(page: $page, perPage: $perPage) {
    pageInfo {
      hasNextPage
      currentPage
      lastPage
      perPage
      total
    }
    media(
      type: ANIME
      sort: [POPULARITY_DESC, SCORE_DESC]
      isAdult: false
    ) {
      id
      idMal
      title {
        romaji
        english
        native
      }
      description
      format
      status
      episodes
      duration
      startDate {
        year
        month
        day
      }
      endDate {
        year
        month
        day
      }
      season
      seasonYear
      countryOfOrigin
      source
      isAdult
      genres
      synonyms
      averageScore
      popularity
      siteUrl
      coverImage {
        extraLarge
        large
        medium
        color
      }
      bannerImage
      trailer {
        id
        site
      }
      tags {
        id
        name
        rank
        isMediaSpoiler
      }
      studios(isMain: true) {
        edges {
          isMain
          node {
            id
            name
          }
        }
      }
      externalLinks {
        url
        site
      }
      characters(
        page: 1
        perPage: 25
        sort: [ROLE, RELEVANCE]
      ) {
        pageInfo {
          hasNextPage
          currentPage
          lastPage
          perPage
          total
        }
        edges {
          role
          node {
            id
            name {
              full
              native
            }
            image {
              large
            }
          }
          voiceActors(language: JAPANESE) {
            id
            name {
              full
              native
            }
            image {
              large
            }
          }
        }
      }
      staff(
        page: 1
        perPage: 25
        sort: [RELEVANCE]
      ) {
        pageInfo {
          hasNextPage
          currentPage
          lastPage
          perPage
          total
        }
        edges {
          role
          node {
            id
            name {
              full
              native
            }
            image {
              large
            }
          }
        }
      }
      relations {
        edges {
          relationType
          node {
            id
            type
            format
            title {
              romaji
              english
              native
            }
          }
        }
      }
    }
  }
}
```

---

## 3. Variables

Пример variables:

```json
{
  "page": 1,
  "perPage": 50
}
```

Это означает:

* запрашивается первая страница;
* максимум 50 Anime в одном ответе.

В фактическом ответе `Page.pageInfo` указано:

```json
{
  "hasNextPage": true,
  "currentPage": 1,
  "lastPage": 100,
  "perPage": 50,
  "total": 5000
}
```

То есть в данном ответе AniList сообщил 5000 элементов и 100 страниц по 50 элементов.

---

# 4. Общая структура ответа

Ответ имеет следующую структуру:

```text
data
└── Page
    ├── pageInfo
    └── media[]
```

---

# 5. Сокращенный пример Response

> Важно: ниже приведен **структурный пример**, а не полный валидный JSON.
> `...` означает, что элементы существуют в реальном ответе, но намеренно опущены.

```json
{
  "data": {
    "Page": {
      "pageInfo": {
        "hasNextPage": true,
        "currentPage": 1,
        "lastPage": 100,
        "perPage": 50,
        "total": 5000
      },
      "media": [
        {
          "id": 16498,
          "idMal": 16498,
          "title": {
            "romaji": "Shingeki no Kyojin",
            "english": "Attack on Titan",
            "native": "進撃の巨人"
          },
          "description": "Several hundred years ago, humans were nearly exterminated by titans...",
          "format": "TV",
          "status": "FINISHED",
          "episodes": 25,
          "duration": 24,
          "startDate": {
            "year": 2013,
            "month": 4,
            "day": 7
          },
          "endDate": {
            "year": 2013,
            "month": 9,
            "day": 28
          },
          "season": "SPRING",
          "seasonYear": 2013,
          "countryOfOrigin": "JP",
          "source": "MANGA",
          "isAdult": false,
          "genres": [
            "Action",
            "Drama",
            "Fantasy",
            "Mystery"
          ],
          "synonyms": [
            "SnK",
            "AoT",
            "Ataque a los Titanes",
            "...",
            "Атака титанов",
            "..."
          ],
          "averageScore": 85,
          "popularity": 1050648,
          "siteUrl": "https://anilist.co/anime/16498",
          "coverImage": {
            "extraLarge": "https://...",
            "large": "https://...",
            "medium": "https://...",
            "color": "#f1a143"
          },
          "bannerImage": "https://...",
          "trailer": {
            "id": "LHtdKWJdif4",
            "site": "youtube"
          },
          "tags": [
            {
              "id": 276,
              "name": "Kaiju",
              "rank": 93,
              "isMediaSpoiler": false
            },
            "..."
            // Всего tags: 29 элементов
          ],
          "studios": {
            "edges": [
              {
                "isMain": true,
                "node": {
                  "id": 858,
                  "name": "WIT STUDIO"
                }
              }
            ]
          },
          "externalLinks": [
            {
              "url": "http://www.crunchyroll.com/attack-on-titan",
              "site": "Crunchyroll"
            },
            "...",
            {
              "url": "https://twitter.com/anime_shingeki?...",
              "site": "Twitter"
            }
            // Всего externalLinks: 6 элементов
          ],
          "characters": {
            "pageInfo": {
              "hasNextPage": true,
              "currentPage": 1,
              "lastPage": 20,
              "perPage": 25,
              "total": 500
            },
            "edges": [
              {
                "role": "MAIN",
                "node": {
                  "id": 40882,
                  "name": {
                    "full": "Eren Yeager",
                    "native": "エレン・イェーガー"
                  },
                  "image": {
                    "large": "https://..."
                  }
                },
                "voiceActors": [
                  {
                    "id": 95672,
                    "name": {
                      "full": "Yuuki Kaji",
                      "native": "梶裕貴"
                    },
                    "image": {
                      "large": "https://..."
                    }
                  }
                ]
              },
              "...",
              {
                "role": "SUPPORTING",
                "node": {
                  "id": 71457,
                  "name": {
                    "full": "Marlo Freudenberg",
                    "native": "マルロ・フロйденберг"
                  },
                  "image": {
                    "large": "https://..."
                  }
                },
                "voiceActors": [
                  {
                    "id": 95002,
                    "name": {
                      "full": "Tomokazu Sugita",
                      "native": "杉田智和"
                    },
                    "image": {
                      "large": "https://..."
                    }
                  }
                ]
              }
              // Всего characters.edges: 25 элементов
            ]
          },
          "staff": {
            "pageInfo": {
              "hasNextPage": true,
              "currentPage": 1,
              "lastPage": 20,
              "perPage": 25,
              "total": 500
            },
            "edges": [
              {
                "role": "Original Creator",
                "node": {
                  "id": 106705,
                  "name": {
                    "full": "Hajime Isayama",
                    "native": "諫山創"
                  },
                  "image": {
                    "large": "https://..."
                  }
                }
              },
              "...",
              {
                "role": "Sound Effects",
                "node": {
                  "id": 119567,
                  "name": {
                    "full": "Shizuo Kurahashi",
                    "native": "倉橋静男"
                  },
                  "image": {
                    "large": "https://..."
                  }
                }
              }
              // Всего staff.edges: 25 элементов
            ]
          },
          "relations": {
            "edges": [
              {
                "relationType": "ADAPTATION",
                "node": {
                  "id": 53390,
                  "type": "MANGA",
                  "format": "MANGA",
                  "title": {
                    "romaji": "Shingeki no Kyojin",
                    "english": "Attack on Titan",
                    "native": "進撃の巨人"
                  }
                }
              },
              "...",
              {
                "relationType": "CHARACTER",
                "node": {
                  "id": 143391,
                  "type": "ANIME",
                  "format": "ONA",
                  "title": {
                    "romaji": "Chiyuki no Fashion Check",
                    "english": null,
                    "native": "千雪のファッションチェック！"
                  }
                }
              }
              // Всего relations.edges: 10 элементов
            ]
          }
        },
        "..."
        // media содержит 50 элементов
      ]
    }
  }
}
```

---

# 6. Структура одного элемента `media`

Каждый объект внутри `media[]` представляет один Anime.

```text
media[]
│
├── id
├── idMal
│
├── title
│   ├── romaji
│   ├── english
│   └── native
│
├── description
├── format
├── status
├── episodes
├── duration
│
├── startDate
│   ├── year
│   ├── month
│   └── day
│
├── endDate
│   ├── year
│   ├── month
│   └── day
│
├── season
├── seasonYear
├── countryOfOrigin
├── source
├── isAdult
│
├── genres[]
├── synonyms[]
│
├── averageScore
├── popularity
├── siteUrl
│
├── coverImage
│   ├── extraLarge
│   ├── large
│   ├── medium
│   └── color
│
├── bannerImage
│
├── trailer
│   ├── id
│   └── site
│
├── tags[]
│   ├── id
│   ├── name
│   ├── rank
│   └── isMediaSpoiler
│
├── studios
│   └── edges[]
│       ├── isMain
│       └── node
│           ├── id
│           └── name
│
├── externalLinks[]
│   ├── url
│   └── site
│
├── characters
│   ├── pageInfo
│   └── edges[]
│       ├── role
│       ├── node
│       │   ├── id
│       │   ├── name
│       │   │   ├── full
│       │   │   └── native
│       │   └── image
│       │       └── large
│       │
│       └── voiceActors[]
│           ├── id
│           ├── name
│           │   ├── full
│           │   └── native
│           └── image
│               └── large
│
├── staff
│   ├── pageInfo
│   └── edges[]
│       ├── role
│       └── node
│           ├── id
│           ├── name
│           │   ├── full
│           │   └── native
│           └── image
│               └── large
│
└── relations
    └── edges[]
        ├── relationType
        └── node
            ├── id
            ├── type
            ├── format
            └── title
                ├── romaji
                ├── english
                └── native
```

---

# 7. Важные особенности массивов

### `media[]`

Главный массив Anime.

В текущем запросе:

```text
perPage = 50
```

Поэтому на первой странице возвращается до **50 Anime**.

В фактическом ответе структура `Page` содержит `media[]`, а следующая страница определяется через `pageInfo.hasNextPage`.

---

### `genres[]`

Массив строк.

Пример:

```json
[
  "Action",
  "Drama",
  "Fantasy",
  "Mystery"
]
```

---

### `synonyms[]`

Массив альтернативных названий.

Может содержать названия на разных языках.

Пример:

```json
[
  "SnK",
  "AoT",
  "Ataque a los Titanes",
  "...",
  "Атака титанов"
]
```

---

### `tags[]`

Массив объектов:

```json
{
  "id": 276,
  "name": "Kaiju",
  "rank": 93,
  "isMediaSpoiler": false
}
```

В приведенном фактическом Anime-примере `tags[]` содержит **29 элементов**.

---

### `studios.edges[]`

Массив студий.

В запросе дополнительно используется:

```graphql
studios(isMain: true)
```

Поэтому запрашиваются только основные студии.

Пример:

```json
{
  "isMain": true,
  "node": {
    "id": 858,
    "name": "WIT STUDIO"
  }
}
```

---

### `externalLinks[]`

Массив внешних ссылок:

```json
{
  "url": "https://...",
  "site": "Crunchyroll"
}
```

В фактическом примере присутствует **6 ссылок**.

---

# 8. Characters

`characters` — это не обычный массив, а объект с собственной пагинацией:

```text
characters
├── pageInfo
└── edges[]
```

Параметры запроса:

```graphql
page: 1
perPage: 25
sort: [ROLE, RELEVANCE]
```

То есть за один запрос запрашивается максимум **25 персонажей**.

Фактический `pageInfo`:

```json
{
  "hasNextPage": true,
  "currentPage": 1,
  "lastPage": 20,
  "perPage": 25,
  "total": 500
}
```

В примере фактически возвращается 25 `edges`.

Каждый `edge` содержит:

```text
edge
├── role
├── node
│   ├── id
│   ├── name
│   │   ├── full
│   │   └── native
│   └── image
│       └── large
│
└── voiceActors[]
    ├── id
    ├── name
    │   ├── full
    │   └── native
    └── image
        └── large
```

`voiceActors` также является массивом и может содержать **несколько voice actor объектов** для одного персонажа.

---

# 9. Staff

`staff` имеет такую же концепцию пагинации:

```text
staff
├── pageInfo
└── edges[]
```

Параметры:

```graphql
page: 1
perPage: 25
sort: [RELEVANCE]
```

В фактическом ответе:

```json
{
  "hasNextPage": true,
  "currentPage": 1,
  "lastPage": 20,
  "perPage": 25,
  "total": 500
}
```

То есть текущая выборка содержит максимум 25 сотрудников.

Структура каждого `edge`:

```text
edge
├── role
└── node
    ├── id
    ├── name
    │   ├── full
    │   └── native
    └── image
        └── large
```

---

# 10. Relations

`relations` содержит связанные Anime/Manga и другие произведения:

```text
relations
└── edges[]
    ├── relationType
    └── node
        ├── id
        ├── type
        ├── format
        └── title
            ├── romaji
            ├── english
            └── native
```

Примеры `relationType` из фактического ответа:

```text
ADAPTATION
ALTERNATIVE
SEQUEL
SPIN_OFF
SIDE_STORY
SUMMARY
PREQUEL
OTHER
CHARACTER
...
```

В данном конкретном ответе первый Anime содержит **10 элементов `relations.edges[]`**.

---

# 11. Вложенная пагинация

В ответе существует несколько уровней пагинации.

### Pagination для Anime

```text
Page.pageInfo
```

Пример:

```json
{
  "currentPage": 1,
  "lastPage": 100,
  "perPage": 50,
  "total": 5000,
  "hasNextPage": true
}
```

### Pagination для Characters

```text
media[].characters.pageInfo
```

### Pagination для Staff

```text
media[].staff.pageInfo
```

Таким образом, один HTTP-запрос может вернуть:

```text
1 Page
 └── до 50 Anime
      ├── до 25 Characters
      │    └── Voice Actors[]
      │
      ├── до 25 Staff
      │
      ├── Tags[]
      ├── Studios[]
      ├── External Links[]
      └── Relations[]
```

---

# 12. Пример одного Anime

Первый Anime из фактического ответа:

```text
id = 16498
idMal = 16498

title:
  romaji  = Shingeki no Kyojin
  english = Attack on Titan
  native  = 進撃の巨人

format      = TV
status      = FINISHED
episodes    = 25
duration    = 24
season      = SPRING
seasonYear  = 2013
country     = JP
source      = MANGA
isAdult     = false

averageScore = 85
popularity   = 1050648
```

Эти значения непосредственно присутствуют в фактическом ответе AniList.

---

# 13. Краткая схема данных для ETL

Для ETL полезно воспринимать ответ следующим образом:

```text
Page
│
├── pageInfo
│
└── media[]
    │
    ├── Basic Anime Data
    │   ├── id
    │   ├── idMal
    │   ├── title
    │   ├── description
    │   ├── format
    │   ├── status
    │   ├── episodes
    │   ├── duration
    │   ├── dates
    │   ├── season
    │   ├── source
    │   ├── genres
    │   ├── synonyms
    │   ├── score
    │   └── popularity
    │
    ├── Images / Trailer
    │   ├── coverImage
    │   ├── bannerImage
    │   └── trailer
    │
    ├── Metadata
    │   ├── tags[]
    │   ├── studios[]
    │   └── externalLinks[]
    │
    ├── Characters
    │   └── characters.edges[]
    │       └── voiceActors[]
    │
    ├── Staff
    │   └── staff.edges[]
    │
    └── Relations
        └── relations.edges[]
```

Эта структура должна рассматриваться как **один Anime с несколькими связанными наборами данных**, а не как плоский объект.
