package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.dictionaries.Genre;

import java.util.List;

public interface GenreRepositoryPort {
    List<Genre> findAllMapped();
}
