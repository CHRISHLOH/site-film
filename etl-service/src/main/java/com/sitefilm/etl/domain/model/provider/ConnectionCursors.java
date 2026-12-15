package com.sitefilm.etl.domain.model.provider;

public record ConnectionCursors(
        Long animeId,
        int charactersCurrentPage,
        int charactersLastPage,
        boolean charactersHasNext,
        int staffCurrentPage,
        int staffLastPage,
        boolean staffHasNext
) {
    public boolean hasMore() {
        return charactersHasNext || staffHasNext;
    }

    public int charactersNextPage() {
        return charactersCurrentPage + 1;
    }

    public int staffNextPage() {
        return staffCurrentPage + 1;
    }
}
