package com.sitefilm.etl.infrastructure.provider.anilist.client.request;

public class AnilistRequest {

    private static final String PAGE_OPEN_PHASE1 = """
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
            """;

    private static final String PAGE_OPEN_PHASE2 = """
            query ($page: Int, $perPage: Int, $charsPage: Int, $staffPage: Int) {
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
            """;

    private static final String MEDIA_ID = "      id\n";

    private static final String MEDIA_FIELDS = """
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
            """;

    private static final String CHARACTERS_CONNECTION_PHASE1 = """
                  characters(
                    page: 1
                    perPage: 25
                    sort: [ROLE, RELEVANCE]
                  ) {
                    pageInfo {
                      hasNextPage
                      currentPage
                      lastPage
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
            """;

    private static final String CHARACTERS_CONNECTION_PHASE2 = """
                  characters(
                    page: $charsPage
                    perPage: 25
                    sort: [ROLE, RELEVANCE]
                  ) {
                    pageInfo {
                      hasNextPage
                      currentPage
                      lastPage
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
            """;

    private static final String STAFF_CONNECTION_PHASE1 = """
                  staff(
                    page: 1
                    perPage: 25
                    sort: [RELEVANCE]
                  ) {
                    pageInfo {
                      hasNextPage
                      currentPage
                      lastPage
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
            """;

    private static final String STAFF_CONNECTION_PHASE2 = """
                  staff(
                    page: $staffPage
                    perPage: 25
                    sort: [RELEVANCE]
                  ) {
                    pageInfo {
                      hasNextPage
                      currentPage
                      lastPage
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
            """;

    private static final String RELATIONS_FRAGMENT = """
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
            """;

    private static final String PAGE_CLOSE = """
                }
              }
            }
            """;

    public static final String ANIME_QUERY = buildPhase1Query();

    public static final String DICTIONARIES_QUERY = buildDictionariesQuery();

    private AnilistRequest() {
    }

    public static String buildDictionariesQuery() {
        return """
                query {
                  genres: GenreCollection
                  tags: MediaTagCollection {
                    id
                    name
                    description
                    category
                    isGeneralSpoiler
                    isAdult
                  }
                  externalLinkSources: ExternalLinkSourceCollection {
                    id
                    site
                    type
                    url
                    language
                    color
                    icon
                  }
                  mediaTypes: __type(name: "MediaType") {
                    enumValues {
                      name
                      description
                    }
                  }
                  mediaFormats: __type(name: "MediaFormat") {
                    enumValues {
                      name
                      description
                    }
                  }
                  mediaStatuses: __type(name: "MediaStatus") {
                    enumValues {
                      name
                      description
                    }
                  }
                  mediaSeasons: __type(name: "MediaSeason") {
                    enumValues {
                      name
                      description
                    }
                  }
                  mediaSources: __type(name: "MediaSource") {
                    enumValues {
                      name
                      description
                    }
                  }
                  mediaRelations: __type(name: "MediaRelation") {
                    enumValues {
                      name
                      description
                    }
                  }
                  characterRoles: __type(name: "CharacterRole") {
                    enumValues {
                      name
                      description
                    }
                  }
                }
                """;
    }

    public static String buildPhase1Query() {
        return new StringBuilder()
                .append(PAGE_OPEN_PHASE1)
                .append(MEDIA_ID)
                .append(MEDIA_FIELDS)
                .append(CHARACTERS_CONNECTION_PHASE1)
                .append(STAFF_CONNECTION_PHASE1)
                .append(RELATIONS_FRAGMENT)
                .append(PAGE_CLOSE)
                .toString();
    }

    public static String buildPhase2Query(boolean includeChars, boolean includeStaff) {
        if (!includeChars && !includeStaff) {
            throw new IllegalArgumentException("At least one connection must be included in phase 2 query");
        }
        StringBuilder sb = new StringBuilder()
                .append(PAGE_OPEN_PHASE2)
                .append(MEDIA_ID);
        if (includeChars) {
            sb.append(CHARACTERS_CONNECTION_PHASE2);
        }
        if (includeStaff) {
            sb.append(STAFF_CONNECTION_PHASE2);
        }
        sb.append(PAGE_CLOSE);
        return sb.toString();
    }
}
