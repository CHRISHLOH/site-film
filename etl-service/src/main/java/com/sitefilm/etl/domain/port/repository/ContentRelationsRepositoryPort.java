package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.ref.ContentRelation;

import java.util.List;

public interface ContentRelationsRepositoryPort {

    void saveRelations(List<ContentRelation> relations);
}
