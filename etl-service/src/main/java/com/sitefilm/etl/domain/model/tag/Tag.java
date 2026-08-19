package com.sitefilm.etl.domain.model.tag;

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
public class Tag {
    private Long id;
    private Long externalId;
    private String name;
    private Source source;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
