package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.Source;

public interface ContentStatusRepositoryPort {

    /**
     * Возвращает id канонического статуса для внешнего статуса источника.
     * Если для пары (source, externalKey) нет маппинга, возвращает id статуса UNKNOWN.
     */
    Short resolveId(Source source, String externalKey);
}
