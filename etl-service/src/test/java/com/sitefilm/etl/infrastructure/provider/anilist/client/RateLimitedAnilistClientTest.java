package com.sitefilm.etl.infrastructure.provider.anilist.client;

import com.sitefilm.etl.infrastructure.provider.anilist.client.response.AniListResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RateLimitedAnilistClientTest {

    @Mock
    private AnilistClient delegate;

    private RateLimitedAnilistClient client;

    @BeforeEach
    void setUp() {
        client = new RateLimitedAnilistClient(delegate);
    }

    @Test
    void getAnimePage_retriesOnTooManyRequests() {
        AniListResponse expected = new AniListResponse(null, null);
        when(delegate.getAnimePage(1, 50))
                .thenThrow(tooManyRequests())
                .thenReturn(expected);

        AniListResponse actual = client.getAnimePage(1, 50);

        assertThat(actual).isSameAs(expected);
        verify(delegate, times(2)).getAnimePage(1, 50);
    }

    @Test
    void getAnimePage_retriesOnServerError() {
        AniListResponse expected = new AniListResponse(null, null);
        when(delegate.getAnimePage(1, 50))
                .thenThrow(serverError())
                .thenReturn(expected);

        AniListResponse actual = client.getAnimePage(1, 50);

        assertThat(actual).isSameAs(expected);
        verify(delegate, times(2)).getAnimePage(1, 50);
    }

    @Test
    void getAnimePage_doesNotRetryGraphQlErrors() {
        when(delegate.getAnimePage(1, 50))
                .thenThrow(new IllegalStateException("AniList GraphQL errors: Invalid page"));

        assertThatThrownBy(() -> client.getAnimePage(1, 50))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("GraphQL errors");

        verify(delegate, times(1)).getAnimePage(1, 50);
    }

    private static HttpClientErrorException tooManyRequests() {
        return HttpClientErrorException.create(
                HttpStatus.TOO_MANY_REQUESTS,
                "Too Many Requests",
                new HttpHeaders(),
                null,
                null
        );
    }

    private static HttpServerErrorException serverError() {
        return HttpServerErrorException.create(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                new HttpHeaders(),
                null,
                null
        );
    }
}
