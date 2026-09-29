package com.sitefilm.etl.domain.model;

import lombok.Getter;

import java.util.stream.Stream;

@Getter
public enum Source {
    TMDB((short) 1, "TMDB"),
    ANILIST((short) 2, "ANILIST"),
    MAL((short) 3, "MAL"),           // резерв под idMal из AniList, не полноценный провайдер
    USER((short) 4, "USER"),         // правки/загрузки обычных пользователей
    MODERATOR((short) 5, "MODERATOR"),
    SYSTEM((short) 6, "SYSTEM");     // автоматические служебные операции (миграции, backfill)

    private final Short id;
    private final String source;

    Source(Short id, String source) {
        this.id = id;
        this.source = source;
    }

    public static Source getBySourceName(String source) {
        return Stream.of(Source.values())
                .filter(contentsource -> contentsource.getSource().equals(source))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Unknown TMDB department: " + source)
                );
    }
}
