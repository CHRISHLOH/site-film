package com.sitefilm.etl.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "anilist")
public class AnilistUrlProperties {
    private String url;
    private int perPage;
    private int connectionPerPage;
    private int batchSize;
    private int rateLimitForPeriod;
    private int rateLimitRefreshPeriodSeconds;
    private int rateLimitTimeoutSeconds;
    private int retryMaxAttempts;
    private long retryInitialIntervalMillis;
    private double retryMultiplier;
}
