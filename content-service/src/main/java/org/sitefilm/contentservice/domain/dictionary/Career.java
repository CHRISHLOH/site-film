package org.sitefilm.contentservice.domain.dictionary;

import java.util.Map;

public record Career(Long id, Short type, Map<String, String> translations) {}