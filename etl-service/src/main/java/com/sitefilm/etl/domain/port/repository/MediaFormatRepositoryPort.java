package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.Source;

public interface MediaFormatRepositoryPort {

    /**
     * Возвращает id канонического формата медиа для внешнего формата источника.
     * Если для пары (source, externalKey) нет маппинга, возвращает null:
     * формат должен быть известен, fallback не подставляется.
     */
    Short resolveId(Source source, String externalKey);
}
