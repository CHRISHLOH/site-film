package com.sitefilm.etl.domain.model.studio;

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
public class Studio {
    private Long id;
    private Long externalId;
    private String name;
    private Source source;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
