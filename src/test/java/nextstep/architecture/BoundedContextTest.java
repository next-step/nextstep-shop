package nextstep.architecture;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import nextstep.member.application.MemberService;
import nextstep.member.application.Orderer;
import nextstep.member.domain.Grade;
import nextstep.order.application.CouponPolicies;
import nextstep.order.domain.CouponPolicy;
import nextstep.order.domain.OrderAmount;
import nextstep.point.application.PointService;
import nextstep.point.domain.Point;
import nextstep.point.domain.PointUsage;
import nextstep.product.application.ProductQuantity;
import nextstep.product.application.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.equivalentTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * 컨텍스트 사이 의존 규칙. 기준은 docs/design/bounded-context.md의 "패키지 의존" 표(TO-BE)다.
 * 운영 코드만 검사한다. 테스트 코드는 상태를 만들려고 다른 컨텍스트의 클래스를 쓸 수 있다.
 */
class BoundedContextTest {

    private static final String[] CONTEXTS = {"member", "product", "coupon", "order", "point"};

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("nextstep");

    @Test
    void 컨텍스트_사이에_순환이_없다() {
        slices().matching("nextstep.(*)..")
                .should().beFreeOfCycles()
                .check(CLASSES);
    }

    @ParameterizedTest
    @ValueSource(strings = {"member", "product", "coupon", "order", "point"})
    void 다른_컨텍스트의_Repository를_쓰지_않는다(String context) {
        noClasses().that().resideOutsideOfPackage("nextstep." + context + "..")
                .should().dependOnClassesThat().resideInAPackage("nextstep." + context + ".infra..")
                .check(CLASSES);
    }

    @Test
    void 회원과_상품은_다른_컨텍스트의_클래스를_쓰지_않는다() {
        noClasses().that().resideInAnyPackage("nextstep.member..", "nextstep.product..")
                .should().dependOnClassesThat(otherContextsThan("member", "product"))
                .check(CLASSES);
    }

    @Test
    void 주문은_회원_상품_포인트의_공개된_클래스만_쓴다() {
        noClasses().that().resideInAPackage("nextstep.order..")
                .should().dependOnClassesThat(otherContextsThan("order")
                        .and(not(anyOf(MemberService.class, Orderer.class, Grade.class,
                                ProductService.class, ProductQuantity.class,
                                PointService.class, Point.class, PointUsage.class))))
                .check(CLASSES);
    }

    @Test
    void 쿠폰은_주문이_정한_할인_정책과_회원_등급만_쓴다() {
        noClasses().that().resideInAPackage("nextstep.coupon..")
                .should().dependOnClassesThat(otherContextsThan("coupon")
                        .and(not(anyOf(CouponPolicy.class, CouponPolicies.class, OrderAmount.class, Grade.class))))
                .check(CLASSES);
    }

    @Test
    void 포인트는_회원_등급만_쓴다() {
        noClasses().that().resideInAPackage("nextstep.point..")
                .should().dependOnClassesThat(otherContextsThan("point").and(not(anyOf(Grade.class))))
                .check(CLASSES);
    }

    /** 주어진 컨텍스트와 공유 커널(common)을 뺀 나머지 컨텍스트의 클래스. */
    private static DescribedPredicate<JavaClass> otherContextsThan(String... own) {
        DescribedPredicate<JavaClass> others = DescribedPredicate.alwaysFalse();
        for (String context : CONTEXTS) {
            if (!java.util.List.of(own).contains(context)) {
                others = others.or(resideInAPackage("nextstep." + context + ".."));
            }
        }
        return others.as("다른 컨텍스트의 클래스");
    }

    private static DescribedPredicate<JavaClass> anyOf(Class<?>... allowed) {
        DescribedPredicate<JavaClass> result = DescribedPredicate.alwaysFalse();
        for (Class<?> type : allowed) {
            result = result.or(equivalentTo(type));
        }
        return result.as("공개된 클래스");
    }
}
