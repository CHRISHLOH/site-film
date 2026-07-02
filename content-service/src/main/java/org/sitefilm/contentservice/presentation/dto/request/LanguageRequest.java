package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record LanguageRequest(@NotBlank String iso6391,
                               @NotNull @NotEmpty Map<String, String> translations) {}