package org.sitefilm.contentservice.domain.dictionary;

import java.util.Map;

public record Genre(Long id, Long externalId, Map<String, String> translations) {}