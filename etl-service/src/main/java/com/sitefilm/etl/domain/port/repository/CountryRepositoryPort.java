package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.dictionaries.Country;

import java.util.List;

public interface CountryRepositoryPort {
    void saveAll(List<Country> countries);
    Country save(Country country);
    List<Country> findAll();
}