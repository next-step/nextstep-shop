package nextstep.architecture;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import nextstep.member.domain.Grade;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(packages = "nextstep", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule modulesAreFreeOfCycles = slices()
            .matching("nextstep.(*)..")
            .should().beFreeOfCycles();

    @ArchTest
    static final ArchRule orderUsesMemberProductCouponAndSharedCode = moduleDependencies("nextstep.order..",
            resideInAnyPackage("nextstep.order..", "nextstep.member..", "nextstep.product..",
                    "nextstep.coupon..", "nextstep.common.domain..", "nextstep.common.log.."));

    @ArchTest
    static final ArchRule couponUsesOnlyGradeFromMember = moduleDependencies("nextstep.coupon..",
            resideInAnyPackage("nextstep.coupon..", "nextstep.common.domain..")
                    .or(DescribedPredicate.describe("member Grade", type -> type.isEquivalentTo(Grade.class))));

    @ArchTest
    static final ArchRule memberUsesOnlySharedDomainCode = moduleDependencies("nextstep.member..",
            resideInAnyPackage("nextstep.member..", "nextstep.common.domain.."));

    @ArchTest
    static final ArchRule productUsesOnlySharedDomainCode = moduleDependencies("nextstep.product..",
            resideInAnyPackage("nextstep.product..", "nextstep.common.domain.."));

    @ArchTest
    static final ArchRule commonDoesNotDependOnBusinessModules = moduleDependencies("nextstep.common..",
            resideInAPackage("nextstep.common.."));

    @ArchTest
    static final ArchRule domainDoesNotDependOnOuterLayers = noClasses()
            .that().resideInAPackage("nextstep..domain..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("nextstep..application..", "nextstep..infra..", "nextstep..ui..");

    @ArchTest
    static final ArchRule applicationAndInfrastructureDoNotDependOnUi = noClasses()
            .that().resideInAnyPackage("nextstep..application..", "nextstep..infra..")
            .should().dependOnClassesThat().resideInAPackage("nextstep..ui..");

    @ArchTest
    static final ArchRule uiDoesNotDependOnInfrastructure = noClasses()
            .that().resideInAPackage("nextstep..ui..")
            .should().dependOnClassesThat().resideInAPackage("nextstep..infra..");

    private static ArchRule moduleDependencies(String module, DescribedPredicate<JavaClass> allowedProjectClasses) {
        return classes().that().resideInAPackage(module)
                .should().onlyDependOnClassesThat(resideInAPackage("nextstep..").negate().or(allowedProjectClasses));
    }
}
