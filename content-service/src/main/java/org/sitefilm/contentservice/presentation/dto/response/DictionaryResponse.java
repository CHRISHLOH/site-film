package org.sitefilm.contentservice.presentation.dto.response;

import java.util.Map;

public record DictionaryResponse(Long id, Map<String, String> translations,
                                  String externalIdOrIso, String label) {}