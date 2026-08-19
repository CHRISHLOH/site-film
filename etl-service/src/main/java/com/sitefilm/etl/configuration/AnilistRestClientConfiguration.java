package com.sitefilm.etl.configuration;

import com.sitefilm.etl.infrastructure.provider.anilist.client.AnilistClient;
import com.sitefilm.etl.infrastructure.provider.anilist.client.RateLimitedAnilistClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class AnilistRestClientConfiguration {

    @Bean
    public AnilistClient anilistClient(AnilistUrlProperties anilistUrlProperties) {
        RestClient restClient = RestClient.builder()
                .baseUrl(anilistUrlProperties.getUrl())
                .build();
        return new AnilistClient(restClient, anilistUrlProperties);
    }

    @Bean
    public RateLimitedAnilistClient rateLimitedAnilistClient(AnilistClient anilistClient,
                                                             AnilistUrlProperties anilistUrlProperties) {
        return new RateLimitedAnilistClient(anilistClient, anilistUrlProperties);
    }
}
