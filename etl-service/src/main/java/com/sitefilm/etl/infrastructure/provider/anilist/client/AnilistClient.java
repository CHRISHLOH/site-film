package com.sitefilm.etl.infrastructure.provider.anilist.client;

import com.sitefilm.etl.configuration.AnilistUrlProperties;
import com.sitefilm.etl.infrastructure.provider.anilist.client.request.AnilistRequest;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.AniListResponse;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.AnilistDictionariesResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static com.sitefilm.etl.infrastructure.provider.anilist.client.request.AnilistRequest.ANIME_QUERY;

@Slf4j
public class AnilistClient {
    private final RestClient restClient;
    private final AnilistUrlProperties urlProperties;

    public AnilistClient(RestClient restClient,
                         AnilistUrlProperties urlProperties) {
        this.restClient = restClient;
        this.urlProperties = urlProperties;
    }

    public AniListResponse postQuery(String query, Map<String, Object> variables) {
        log.debug("AniList request: query={}, variables={}", query, variables);
        return restClient.post()
                .uri(urlProperties.getUrl())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "query", query,
                        "variables", variables
                ))
                .retrieve()
                .body(AniListResponse.class);
    }

    public String postRawQuery(String query, Map<String, Object> variables) {
        return restClient.post()
                .uri(urlProperties.getUrl())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "query", query,
                        "variables", variables
                ))
                .retrieve()
                .body(String.class);
    }

    public AniListResponse getAnimePage(int page, int perPage) {
        return postQuery(ANIME_QUERY, Map.of("page", page, "perPage", perPage));
    }

    public AniListResponse postPageQuery(String query, int page, int perPage, int charsPage, int staffPage) {
        return postQuery(query, Map.of(
                "page", page,
                "perPage", perPage,
                "charsPage", charsPage,
                "staffPage", staffPage
        ));
    }

    public AnilistDictionariesResponse getDictionaries() {
        log.debug("AniList dictionaries request");
        return restClient.post()
                .uri(urlProperties.getUrl())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("query", AnilistRequest.DICTIONARIES_QUERY))
                .retrieve()
                .body(AnilistDictionariesResponse.class);
    }
}
