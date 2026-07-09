package com.sitefilm.etl.domain.model.dictionaries;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
@AllArgsConstructor
public class Language{
    private Short id;
    private String iso_639_1;
    private Map<String, String> translations;
}