package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.dictionaries.Language;

import java.util.List;

public interface LanguageRepositoryPort {
    void saveAll(List<Language> languages);
    Language save(Language language);
    List<Language> findAll();
}