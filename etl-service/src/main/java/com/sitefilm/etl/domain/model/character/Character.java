package com.sitefilm.etl.domain.model.character;

import com.sitefilm.etl.domain.model.Source;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Character {
    private Long id;
    private Long externalId;
    private String originalName;
    private String nativeName;
    private String imageUrl;
    private String description;
    private Source source;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
