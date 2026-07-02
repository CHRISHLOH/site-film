package org.sitefilm.contentservice.infrastructure.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class ContentLocaleResolver {

    public static final String DEFAULT_LOCALE = "en-US";
    private static final String LANG_PARAM = "lang";

    public String resolve(HttpServletRequest request) {
        String langParam = request.getParameter(LANG_PARAM);
        if (langParam != null && !langParam.isBlank()) {
            return normalizeLocale(langParam);
        }

        String acceptLang = request.getHeader("Accept-Language");
        if (acceptLang != null && !acceptLang.isBlank()) {
            Locale locale = Locale.forLanguageTag(acceptLang.split(",")[0].trim());
            return normalizeLocale(locale.toLanguageTag());
        }

        return DEFAULT_LOCALE;
    }

    private String normalizeLocale(String locale) {
        if (locale == null || locale.isBlank()) {
            return DEFAULT_LOCALE;
        }
        if (locale.contains("_")) {
            locale = locale.replace("_", "-");
        }
        return locale;
    }
}