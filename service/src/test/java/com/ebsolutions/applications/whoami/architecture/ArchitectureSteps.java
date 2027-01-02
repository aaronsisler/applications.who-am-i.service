package com.ebsolutions.applications.whoami.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.ebsolutions.applications.whoami.Application;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.validation.annotation.Validated;

/**
 * Rules inside each module: every module is a hexagon. The ".." wildcards make each rule cover
 * app-user and any module added later. Rules BETWEEN modules are Spring Modulith's job, checked by
 * the first scenario.
 */
public class ArchitectureSteps {
  private static final String ROOT = "com.ebsolutions.applications.whoami";
  private static JavaClasses classes;

  @Given("the production code of the application")
  public void theProductionCode() {
    if (classes == null) {
      classes =
          new ClassFileImporter()
              .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
              .importPackages(ROOT);
    }
  }

  /** Covers the controllers and the generated *Api interfaces they implement (ADR 0021). */
  @Then("no web adapter class turns off Spring MVC's built-in validation")
  public void noWebAdapterClassIsValidated() {
    noClasses()
        .that()
        .resideInAPackage("..adapter.in.web..")
        .should()
        .beAnnotatedWith(Validated.class)
        .because(
            "@Validated swaps Spring MVC's built-in validation for a proxy whose errors become"
                + " 500s instead of 400s (ADR 0021)")
        .allowEmptyShould(true)
        .check(classes);
  }

  /** Named interfaces, allowedDependencies and no cycles (ADR 0002). */
  @Then("every module keeps to the dependencies it declares")
  public void everyModuleKeepsToTheDependenciesItDeclares() {
    ApplicationModules.of(Application.class).verify();
  }

  /**
   * ADR 0001, 0015. Jackson only as com.fasterxml.jackson, so the UUID library stays allowed (ADR
   * 0014).
   */
  @Then("no domain or application class depends on Spring, Lombok, MapStruct, Jackson or JDBC")
  public void noDomainOrApplicationClassDependsOnFrameworks() {
    noClasses()
        .that()
        .resideInAnyPackage("..domain..", "..application..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage(
            "org.springframework..",
            "lombok..",
            "org.mapstruct..",
            "com.fasterxml.jackson..",
            "tools.jackson..",
            "java.sql..",
            "javax.sql..",
            "jakarta.persistence..")
        .because("business rules stay plain Java, testable without a framework (ADR 0001)")
        .allowEmptyShould(true)
        .check(classes);
  }

  @Then("no adapter class depends on a use case implementation")
  public void noAdapterClassDependsOnAUseCaseImplementation() {
    noClasses()
        .that()
        .resideInAPackage("..adapter..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("..application.service..")
        .because("adapters depend on ports, never on service implementations (ADR 0001)")
        .allowEmptyShould(true)
        .check(classes);
  }

  @Then("no inbound adapter depends on an outbound adapter, or the other way round")
  public void inboundAndOutboundAdaptersAreIndependent() {
    noClasses()
        .that()
        .resideInAPackage("..adapter.in..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("..adapter.out..")
        .because("inbound and outbound adapters never depend on each other (ADR 0001)")
        .allowEmptyShould(true)
        .check(classes);
    noClasses()
        .that()
        .resideInAPackage("..adapter.out..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("..adapter.in..")
        .because("inbound and outbound adapters never depend on each other (ADR 0001)")
        .allowEmptyShould(true)
        .check(classes);
  }

  @Then("only web adapter classes use code generated from the contracts")
  public void onlyWebAdapterClassesUseGeneratedCode() {
    noClasses()
        .that()
        .resideOutsideOfPackage("..adapter.in.web..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("..adapter.in.web.generated..")
        .because("generated models are the API's shape, not the core's (ADR 0006)")
        .allowEmptyShould(true)
        .check(classes);
  }
}
