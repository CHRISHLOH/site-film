package com.sitefilm.etl.infrastructure.provider.anilist.client;

import com.sitefilm.etl.configuration.AnilistUrlProperties;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.AniListResponse;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.AnilistDictionariesResponse;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.Map;
import java.util.function.Supplier;

@Slf4j
@Component
public class RateLimitedAnilistClient {
    private final AnilistClient delegate;
    private final RateLimiter rateLimiter;
    private final Retry retry;

    public RateLimitedAnilistClient(AnilistClient delegate, AnilistUrlProperties properties) {
        this.delegate = delegate;

        this.rateLimiter = RateLimiter.of(
                "anilist",
                RateLimiterConfig.custom()
                        .limitForPeriod(properties.getRateLimitForPeriod())
                        .limitRefreshPeriod(Duration.ofSeconds(properties.getRateLimitRefreshPeriodSeconds()))
                        .timeoutDuration(Duration.ofSeconds(properties.getRateLimitTimeoutSeconds()))
                        .build()
        );

        this.retry = Retry.of(
                "anilist-retry",
                RetryConfig.custom()
                        .maxAttempts(properties.getRetryMaxAttempts())
                        .intervalFunction(
                                IntervalFunction.ofExponentialBackoff(
                                        properties.getRetryInitialIntervalMillis(),
                                        properties.getRetryMultiplier()))
                        .retryOnException(this::isRetryable)
                        .build()
        );
    }

    private boolean isRetryable(Throwable e) {
        return e instanceof RequestNotPermitted
                || e instanceof SocketTimeoutException
                || e instanceof ResourceAccessException
                || e instanceof HttpClientErrorException.TooManyRequests
                || e instanceof HttpServerErrorException;
    }

    private <T> T callRateLimited(Supplier<T> supplier) {
        Supplier<T> decorated =
                Retry.decorateSupplier(
                        retry,
                        RateLimiter.decorateSupplier(rateLimiter, supplier)
                );
        return decorated.get();
    }

    public AniListResponse postQuery(String query, Map<String, Object> variables) {
        return callRateLimited(() -> delegate.postQuery(query, variables));
    }

    public String postRawQuery(String query, Map<String, Object> variables) {
        return callRateLimited(() -> delegate.postRawQuery(query, variables));
    }

    public AniListResponse getAnimePage(int page, int perPage) {
        return callRateLimited(() -> delegate.getAnimePage(page, perPage));
    }

    public AniListResponse postPageQuery(String query, int page, int perPage, int charsPage, int staffPage) {
        return callRateLimited(() -> delegate.postPageQuery(query, page, perPage, charsPage, staffPage));
    }

    public AnilistDictionariesResponse getDictionaries() {
        return callRateLimited(delegate::getDictionaries);
    }
}
