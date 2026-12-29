package com.github.dudekmat.catmanagement

import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.junit.AnalyzeClasses
import com.tngtech.archunit.junit.ArchTest
import com.tngtech.archunit.lang.ArchRule
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses

private const val BASE = "com.github.dudekmat.catmanagement"

@AnalyzeClasses(packages = [BASE], importOptions = [ImportOption.DoNotIncludeTests::class])
class ArchitectureTest {

    @ArchTest
    val `domain model depends on no framework, port or adapter`: ArchRule = classes()
        .that().resideInAPackage("..application.domain.model..")
        .should().onlyDependOnClassesThat().resideInAnyPackage(
            "..application.domain.model..", "$BASE.common.error..", "java..", "kotlin..", "org.jetbrains.annotations..",
        )

    @ArchTest
    val `application does not depend on adapters`: ArchRule = noClasses()
        .that().resideInAPackage("..application..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "..adapter..", "jakarta.persistence..", "jakarta.servlet..", "org.springframework.web..",
            "org.springframework.data..", "org.springframework.security..",
        )

    @ArchTest
    val `ports do not depend on services`: ArchRule = noClasses()
        .that().resideInAPackage("..application.port..")
        .should().dependOnClassesThat().resideInAPackage("..application.domain.service..")

    @ArchTest
    val `web adapters go through ports`: ArchRule = noClasses()
        .that().resideInAPackage("..adapter.in..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "..adapter.out..", "..application.port.out..", "..application.domain.service..",
        )

    @ArchTest
    val `outgoing adapters do not use incoming adapters or services`: ArchRule = noClasses()
        .that().resideInAPackage("..adapter.out..")
        .should().dependOnClassesThat().resideInAnyPackage("..adapter.in..", "..application.domain.service..")

    @ArchTest
    val `common does not depend on a context`: ArchRule = noClasses()
        .that().resideInAPackage("$BASE.common..")
        .should().dependOnClassesThat().resideInAnyPackage("$BASE.user..", "$BASE.food..", "$BASE.cat..")

    @ArchTest
    val `user is independent`: ArchRule = noClasses()
        .that().resideInAPackage("$BASE.user..")
        .should().dependOnClassesThat().resideInAnyPackage("$BASE.food..", "$BASE.cat..")

    @ArchTest
    val `food is independent`: ArchRule = noClasses()
        .that().resideInAPackage("$BASE.food..")
        .should().dependOnClassesThat().resideInAnyPackage("$BASE.user..", "$BASE.cat..")

    @ArchTest
    val `cat does not depend on user`: ArchRule = noClasses()
        .that().resideInAPackage("$BASE.cat..")
        .should().dependOnClassesThat().resideInAPackage("$BASE.user..")

    @ArchTest
    val `cat reaches food only from its food adapter`: ArchRule = noClasses()
        .that().resideInAPackage("$BASE.cat..").and().resideOutsideOfPackage("$BASE.cat.adapter.out.food..")
        .should().dependOnClassesThat().resideInAPackage("$BASE.food..")

    @ArchTest
    val `cat uses only the incoming ports of food`: ArchRule = noClasses()
        .that().resideInAPackage("$BASE.cat..")
        .should().dependOnClassesThat().resideInAnyPackage(
            "$BASE.food.adapter..", "$BASE.food.application.port.out..", "$BASE.food.application.domain.service..",
        )
}
