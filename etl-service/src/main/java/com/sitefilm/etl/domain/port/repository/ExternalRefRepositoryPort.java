package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.enums.ExternalRefEntityType;
import com.sitefilm.etl.domain.model.enums.ExternalRefKind;
import com.sitefilm.etl.domain.model.ref.ExternalRefRow;

import java.util.List;
import java.util.Map;

public interface ExternalRefRepositoryPort {

    Long findEntityId(Source source, ExternalRefKind kind, long externalId);

    Map<Long, Long> findEntityIds(Source source, ExternalRefKind kind, List<Long> externalIds);

    void saveRef(Source source, ExternalRefKind kind, long externalId, ExternalRefEntityType entityType, long entityId);

    void saveRefs(List<ExternalRefRow> rows);
}
