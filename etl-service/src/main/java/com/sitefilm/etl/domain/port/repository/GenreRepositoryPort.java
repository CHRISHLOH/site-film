package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.dictionaries.Genre;

import java.util.List;

public interface GenreRepositoryPort {
    void saveAll(List<Genre> genres);
    Genre save(Genre genre);
    List<Genre> findAll();
    Genre saveByName(String name, Source source);
}
