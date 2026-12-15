package com.sitefilm.etl.infrastructure.provider.anilist.client.request;

import java.util.LinkedHashMap;
import java.util.Map;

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
                  sort: [ID_ASC]
                  isAdult: false
                ) {
            """;

    private static final String PAGE_OPEN_PHASE2_TEMPLATE = """
            query (%s) {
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
                  sort: [ID_ASC]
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
                  coverImage {
                    extraLarge
                    large
                    medium
                    color
                  }
                  tags {
                    id
                    name
                    rank
                    isMediaSpoiler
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

    private static final String INTROSPECTION_QUERY = """
            query {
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
            }
            """;

    public static final String ANIME_QUERY = buildPhase1Query();

    private AnilistRequest() {
    }

    public static String buildIntrospectionQuery() {
        return INTROSPECTION_QUERY;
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

        StringBuilder variables = new StringBuilder("$page: Int, $perPage: Int");
        if (includeChars) {
            variables.append(", $charsPage: Int");
        }
        if (includeStaff) {
            variables.append(", $staffPage: Int");
        }

        StringBuilder query = new StringBuilder()
                .append(PAGE_OPEN_PHASE2_TEMPLATE.formatted(variables))
                .append(MEDIA_ID);
        if (includeChars) {
            query.append(CHARACTERS_CONNECTION_PHASE2);
        }
        if (includeStaff) {
            query.append(STAFF_CONNECTION_PHASE2);
        }
        query.append(PAGE_CLOSE);
        return query.toString();
    }

    public static Map<String, Object> buildPhase2Variables(
            int page,
            int perPage,
            int charsPage,
            int staffPage,
            boolean includeChars,
            boolean includeStaff
    ) {
        if (!includeChars && !includeStaff) {
            throw new IllegalArgumentException("At least one connection must be included in phase 2 variables");
        }

        Map<String, Object> variables = new LinkedHashMap<>();
        variables.put("page", page);
        variables.put("perPage", perPage);
        if (includeChars) {
            variables.put("charsPage", charsPage);
        }
        if (includeStaff) {
            variables.put("staffPage", staffPage);
        }
        return variables;
    }
}
