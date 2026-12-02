package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.dictionaries.Country;

import java.util.List;

public interface CountryRepositoryPort {
    List<Country> findAllMapped();
}
