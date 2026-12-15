package com.sitefilm.etl.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class AnilistRestClientConfiguration {
    private final AnilistUrlProperties anilistUrlProperties;

    @Bean
    @Qualifier("anilist")
    public RestClient anilistRestClient() {
        return RestClient.builder()
                .baseUrl(anilistUrlProperties.getUrl())
                .build();
    }
}
