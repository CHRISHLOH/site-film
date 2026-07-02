package org.sitefilm.contentservice.application.dto.dictionary;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record UpdateGenreCommand(Long externalId, @NotNull @NotEmpty Map<String, String> translations) {}