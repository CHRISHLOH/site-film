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
                String iso639 = translation.getIso639();
                String iso3166 = translation.getIso3166();
                if (!ISO_639_1.contains(iso639) || !ISO_3166_1.contains(iso3166)) {
                    continue;
                }
                SeriesDataTranslations data = translation.getData();
                String title = data != null && data.getName() != null && !data.getName().isBlank()
                        ? data.getName() : null;
                String description = data != null && data.getOverview() != null && !data.getOverview().isBlank()
                        ? data.getOverview() : null;
                result.add(new DataContentTranslation(
                        localeRegistry.locale639ToDB(iso639), title, description, null));
            }
        }
        result.add(requestTranslation(requestName, requestOverview));
        return addMissingTranslations(result);
    }
}
