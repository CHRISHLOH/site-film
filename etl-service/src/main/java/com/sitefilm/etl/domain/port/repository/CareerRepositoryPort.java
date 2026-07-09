package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.dictionaries.Career;

import java.util.List;

public interface CareerRepositoryPort {
    void saveAll(List<Career> careers);
    Career save(Career career);
    List<Career> findAll();
}