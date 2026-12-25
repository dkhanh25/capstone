package com.eterate;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

class ArchitectureTests {

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.eterate");

    @Test
    void layersOnlyCallDownwards() {
        layeredArchitecture().consideringOnlyDependenciesInLayers()
                .optionalLayer("Controller").definedBy("com.eterate.controller..")
                .layer("Service").definedBy("com.eterate.service..")
                .layer("Repository").definedBy("com.eterate.repository..")
                .layer("Security").definedBy("com.eterate.security..")
                .whereLayer("Controller").mayNotBeAccessedByAnyLayer()
                .whereLayer("Service").mayOnlyBeAccessedByLayers("Controller", "Security")
                .whereLayer("Repository").mayOnlyBeAccessedByLayers("Service")
                .check(classes);
    }

    @Test
    void controllersNeverExposeEntities() {
        noClasses().that().resideInAPackage("com.eterate.controller..")
                .should().dependOnClassesThat().resideInAPackage("com.eterate.common.entity..")
                .allowEmptyShould(true)
                .check(classes);
    }

    @Test
    void commonDoesNotDependOnLayers() {
        noClasses().that().resideInAPackage("com.eterate.common..")
                .should().dependOnClassesThat().resideInAnyPackage("com.eterate.controller..",
                        "com.eterate.service..", "com.eterate.repository..")
                .check(classes);
    }
}
