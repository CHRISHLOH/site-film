package com.sitefilm.etl.infrastructure.provider.anilist.client;

import com.sitefilm.etl.configuration.AnilistUrlProperties;
import com.sitefilm.etl.infrastructure.provider.anilist.client.request.AnilistRequest;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.AniListResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
public class AnilistClient {
    private final RestClient restClient;
    private final AnilistUrlProperties urlProperties;

    public AnilistClient(@Qualifier("anilist") RestClient restClient,
                         AnilistUrlProperties urlProperties) {
        this.restClient = restClient;
        this.urlProperties = urlProperties;
    }

    public AniListResponse postQuery(String query, Map<String, Object> variables) {
        log.debug("AniList request: query={}, variables={}", query, variables);
        AniListResponse response = restClient.post()
                .uri(urlProperties.getUrl())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "query", query,
                        "variables", variables
                ))
                .retrieve()
                .body(AniListResponse.class);

        validateResponse(response);
        return response;
    }

    public String postIntrospection() {
        log.debug("AniList introspection request");
        return restClient.post()
                .uri(urlProperties.getUrl())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("query", AnilistRequest.buildIntrospectionQuery()))
                .retrieve()
                .body(String.class);
    }

    public AniListResponse getAnimePage(int page, int perPage) {
        return postQuery(
                AnilistRequest.buildPhase1Query(),
                Map.of("page", page, "perPage", perPage)
        );
    }

    public AniListResponse getConnectionsPage(
            int page,
            int perPage,
            int charsPage,
            int staffPage,
            boolean includeChars,
            boolean includeStaff
    ) {
        return postQuery(
                AnilistRequest.buildPhase2Query(includeChars, includeStaff),
                AnilistRequest.buildPhase2Variables(page, perPage, charsPage, staffPage, includeChars, includeStaff)
        );
    }

    private void validateResponse(AniListResponse response) {
        if (response == null) {
            throw new IllegalStateException("AniList returned empty response");
        }
        if (response.errors() != null && !response.errors().isEmpty()) {
            String messages = response.errors().stream()
                    .map(AniListResponse.GraphQlError::message)
                    .collect(Collectors.joining("; "));
            throw new IllegalStateException("AniList GraphQL errors: " + messages);
        }
    }
}
