package com.sitefilm.etl.domain.model.dictionaries;

import lombok.*;

import java.util.Map;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Country{
    private Short id;
    private String iso_3166_1;
    private Map<String, String> translations;
}
