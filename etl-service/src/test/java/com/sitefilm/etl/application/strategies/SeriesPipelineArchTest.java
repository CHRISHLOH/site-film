package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
import com.sitefilm.etl.application.strategies.tmdb.PersistEpisodeRelationships;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class SeriesPipelineArchTest {

    private static final String STRATEGIES_PKG = "com.sitefilm.etl.application.strategies";

    @Test
    void onlyPersistEpisodeRelationshipsAccessesSeriesExtras() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(STRATEGIES_PKG)
                .and().areNotAssignableTo(PersistEpisodeRelationships.class)
                .should().callMethod(ContentLoadContext.class, "seriesExtras");

        rule.check(new ClassFileImporter().importPackages(STRATEGIES_PKG));
    }
}
