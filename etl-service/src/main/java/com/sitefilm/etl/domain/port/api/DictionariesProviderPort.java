package com.sitefilm.etl.domain.port.api;

import com.sitefilm.etl.domain.model.provider.ProviderCareer;
import com.sitefilm.etl.domain.model.provider.ProviderCountry;
import com.sitefilm.etl.domain.model.provider.ProviderGenre;
import com.sitefilm.etl.domain.model.provider.ProviderLanguage;

import java.util.List;

public interface DictionariesProviderPort {
    List<ProviderGenre> fetchGenres();
    List<ProviderCareer> fetchCareers();
    List<ProviderCountry> fetchCountries();
    List<ProviderLanguage> fetchLanguages();
}