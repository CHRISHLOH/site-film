package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record CareerRequest(@NotNull Short type,
                             @NotNull @NotEmpty Map<String, String> translations) {}