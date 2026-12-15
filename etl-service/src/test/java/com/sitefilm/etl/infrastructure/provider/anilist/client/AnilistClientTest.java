package com.sitefilm.etl.infrastructure.provider.anilist.client;

import com.sitefilm.etl.configuration.AnilistUrlProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.HttpMethod.POST;

class AnilistClientTest {

    private MockRestServiceServer server;
    private AnilistClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new AnilistClient(builder.build(), new AnilistUrlProperties());
    }

    @Test
    void graphQlErrorsThrowIllegalState() {
        server.expect(requestTo("https://graphql.anilist.co"))
                .andExpect(method(POST))
                .andRespond(withSuccess("{\"data\":null,\"errors\":[{\"message\":\"boom\"}]}",
                        MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.getAnimePage(1, 50))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("boom");
        server.verify();
    }

    @Test
    void emptyResponseThrowsIllegalState() {
        server.expect(requestTo("https://graphql.anilist.co"))
                .andExpect(method(POST))
                .andRespond(withNoContent());

        assertThatThrownBy(() -> client.getAnimePage(1, 50))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("empty response");
        server.verify();
    }
}
