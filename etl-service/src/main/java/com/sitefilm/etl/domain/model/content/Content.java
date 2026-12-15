package com.sitefilm.etl.domain.model.content;

import com.sitefilm.etl.domain.model.ref.ContentGenre;
import com.sitefilm.etl.domain.model.content.enums.AgeRating;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.Source;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Content {
    private Long id;
    private String originalTitle;
    private ContentType contentType;
    private Short statusId;
    private AgeRating ageRating;
    private String posterUrl;
    private Long externalId;
    private Source source;
    private List<DataContentTranslation> translations;
    private Set<ContentGenre> genres;
    private Set<Short> countries;
    private Set<Short> spokenLanguages;
    private Short originalLanguageId;
    private Short mediaFormatId;
    private Boolean isAdult;
    private Short originCountryId;
    private Details details;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}