package org.sitefilm.contentservice.domain.dictionary;

import java.util.Map;

public record Language(Long id, String iso6391, Map<String, String> translations) {}