package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.dictionaries.Language;

import java.util.List;

public interface LanguageRepositoryPort {
    List<Language> findAllMapped();
}
