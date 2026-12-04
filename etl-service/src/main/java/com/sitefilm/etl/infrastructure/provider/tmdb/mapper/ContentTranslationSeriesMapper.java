package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesDataTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslationsDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ContentTranslationSeriesMapper extends AbstractContentTranslationMapper {

    public ContentTranslationSeriesMapper(LocaleRegistry localeRegistry) {
        super(localeRegistry);
    }

    public List<DataContentTranslation> aggregate(List<SeriesTranslationsDto> translations,
                                                  String requestName,
                                                  String requestOverview) {
        List<DataContentTranslation> result = new ArrayList<>();
        if (translations != null) {
            for (SeriesTranslationsDto translation : translations) {
                SeriesDataTranslations data = translation.getData();
                toTranslation(translation.getIso639(), translation.getIso3166(),
                        data == null ? null : data.getName(),
                        data == null ? null : data.getOverview())
                        .ifPresent(result::add);
            }
        }
        result.add(requestTranslation(requestName, requestOverview));
        return addMissingTranslations(result);
    }
}
