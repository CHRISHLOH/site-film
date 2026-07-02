package org.sitefilm.contentservice.domain.dictionary;

import java.util.Map;

public record Country(Long id, String iso31661, Map<String, String> translations) {}