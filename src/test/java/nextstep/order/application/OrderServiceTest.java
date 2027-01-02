package nextstep.order.application;

import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.application.CouponService;
import nextstep.coupon.domain.Coupon;
import nextstep.fake.FakeCouponRepository;
import nextstep.fake.FakeMailGateway;
import nextstep.fake.FakeMailGateway.Mail;
import nextstep.fake.FakeMemberPointRepository;
import nextstep.fake.FakeMemberRepository;
import nextstep.fake.FakePaymentGateway;
import nextstep.fake.FakePaymentGateway.Payment;
import nextstep.fake.FakeProductRepository;
import nextstep.member.application.MemberService;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.point.application.PointService;
import nextstep.product.application.ProductService;
import nextstep.product.domain.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static nextstep.fixture.MemberBuilder.aMember;
import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 레거시 OrderService의 현재 동작을 고정하는 테스트(특성 테스트).
 * 기대값은 리팩터링 전 코드가 돌려준 값이다. 이상해 보여도 지금은 정답이며, 리팩터링이 끝날 때까지 고치지 않는다.
 * 별도 언급이 없으면 평일(수요일)에 주문한다.
 */
class OrderServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 12, 16);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 12, 20);

    private final FakeMemberRepository memberRepository = new FakeMemberRepository();
    private final FakeProductRepository productRepository = new FakeProductRepository();
    private final FakeCouponRepository couponRepository = new FakeCouponRepository();
    private final FakePaymentGateway paymentGateway = new FakePaymentGateway();
    private final FakeMailGateway mailGateway = new FakeMailGateway();

    private OrderService orderServiceOn(LocalDate date) {
        Clock clock = Clock.fixed(date.atStartOfDay(ZONE).toInstant(), ZONE);
        return new OrderService(new MemberService(memberRepository), new ProductService(productRepository), new CouponService(couponRepository), new PointService(new FakeMemberPointRepository()),
                paymentGateway, mailGateway, clock);
    }

    private final OrderService orderService = orderServiceOn(WEDNESDAY);

    private Member 회원(Grade grade) {
        return memberRepository.save(aMember().grade(grade).build());
    }

    private Product 상품(int price) {
        return productRepository.save(aProduct().price(price).build());
    }

    private Coupon 쿠폰(Coupon coupon) {
        return couponRepository.save(coupon);
    }

    private int 한개_주문(Member member, Product product) {
        return orderService.order(member.getId(), List.of(product.getId()), List.of(1), null);
    }

    private int 한개_주문(Member member, Product product, Coupon coupon) {
        return orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode());
    }

    @Nested
    @DisplayName("등급 할인과 배송비")
    class GradeAndShipping {

        @Test
        void 일반_회원은_할인_없이_50000원_미만이면_배송비_3000원이_붙는다() {
            assertThat(한개_주문(회원(Grade.NORMAL), 상품(20_000))).isEqualTo(23_000);
        }

        @Test
        void 골드_회원은_5퍼센트_할인되고_50000원_이상이면_배송비가_없다() {
            // 60,000 × 0.95 = 57,000
            assertThat(한개_주문(회원(Grade.GOLD), 상품(60_000))).isEqualTo(57_000);
        }

        @Test
        void 골드_회원_할인_금액의_원_미만은_버린다() {
            // 10,001 × 0.95 = 9,500.95 → 9,500 + 배송비 3,000
            assertThat(한개_주문(회원(Grade.GOLD), 상품(10_001))).isEqualTo(12_500);
        }

        @Test
        void 배송비_기준은_등급_할인_후_금액이다() {
            // 52,000 × 0.95 = 49,400 → 50,000 미만이라 배송비 3,000
            assertThat(한개_주문(회원(Grade.GOLD), 상품(52_000))).isEqualTo(52_400);
        }

        @Test
        void VIP_회원은_10퍼센트_할인되고_금액과_관계없이_배송비가_없다() {
            // 20,000 × 0.9 = 18,000
            assertThat(한개_주문(회원(Grade.VIP), 상품(20_000))).isEqualTo(18_000);
        }

        @Test
        void 정확히_50000원이면_배송비가_없다() {
            assertThat(한개_주문(회원(Grade.NORMAL), 상품(50_000))).isEqualTo(50_000);
        }

        @Test
        void 금액이_50000원보다_적으면_배송비가_붙는다() {
            assertThat(한개_주문(회원(Grade.NORMAL), 상품(49_000))).isEqualTo(52_000);
        }
    }

    @Nested
    @DisplayName("정액·정률 쿠폰")
    class AmountAndRateCoupon {

        @Test
        void 정액_쿠폰은_등급_할인_후_금액에서_쿠폰_금액을_뺀다() {
            Coupon coupon = 쿠폰(aCoupon().fixedAmount(6_000).build());

            // 20,000 - 6,000 = 14,000 + 배송비 3,000
            assertThat(한개_주문(회원(Grade.NORMAL), 상품(20_000), coupon)).isEqualTo(17_000);
        }

        @Test
        void 정액_쿠폰_할인은_등급_할인_후_금액까지만_적용되고_배송비는_그대로_붙는다() {
            Coupon coupon = 쿠폰(aCoupon().fixedAmount(5_000).build());

            // 1,000원까지만 할인 → 0 + 배송비 3,000 (3단계 버그 수정 전에는 -1,000원이었다)
            assertThat(한개_주문(회원(Grade.NORMAL), 상품(1_000), coupon)).isEqualTo(3_000);
        }

        @Test
        void 정률_쿠폰_할인액의_원_미만은_버린다() {
            Coupon coupon = 쿠폰(aCoupon().rate(10).build());

            // 12,345 × 10 / 100 = 1,234 → 11,111 + 배송비 3,000
            assertThat(한개_주문(회원(Grade.NORMAL), 상품(12_345), coupon)).isEqualTo(14_111);
        }

        @Test
        void 쿠폰_코드가_없으면_쿠폰_없이_주문한다() {
            Member member = 회원(Grade.NORMAL);
            Product product = 상품(20_000);

            int total = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

            assertThat(total).isEqualTo(23_000);
        }

        @Test
        void 등록되지_않은_쿠폰_코드로_주문하면_NullPointerException이_난다() {
            Member member = 회원(Grade.NORMAL);
            Product product = 상품(20_000);

            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(1), "NOT-EXISTS"))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("무료 배송 쿠폰")
    class FreeShippingCoupon {

        @Test
        void 상품_금액_합계가_10000원_이상이면_배송비가_붙지_않는다() {
            Coupon coupon = 쿠폰(aCoupon().freeShipping().build());

            assertThat(한개_주문(회원(Grade.NORMAL), 상품(20_000), coupon)).isEqualTo(20_000);
        }

        @Test
        void 금액은_할인하지_않는다() {
            Coupon coupon = 쿠폰(aCoupon().freeShipping().build());

            // 40,000 × 0.95 = 38,000, 배송비만 없다
            assertThat(한개_주문(회원(Grade.GOLD), 상품(40_000), coupon)).isEqualTo(38_000);
        }

        @Test
        void 기준은_할인_전_상품_금액_합계다() {
            Coupon coupon = 쿠폰(aCoupon().freeShipping().build());

            // 10,000 × 0.95 = 9,500 이지만 할인 전 합계가 10,000이라 적용
            assertThat(한개_주문(회원(Grade.GOLD), 상품(10_000), coupon)).isEqualTo(9_500);
        }

        @Test
        void 상품_금액_합계가_10000원_미만이면_적용되지_않고_배송비가_붙는다() {
            Coupon coupon = 쿠폰(aCoupon().freeShipping().build());

            assertThat(한개_주문(회원(Grade.NORMAL), 상품(9_999), coupon)).isEqualTo(12_999);
        }

        @Test
        void VIP_회원이_쓰면_주문을_거절한다() {
            Coupon coupon = 쿠폰(aCoupon().freeShipping().build());
            Member vip = 회원(Grade.VIP);
            Product product = 상품(20_000);

            assertThatThrownBy(() -> 한개_주문(vip, product, coupon))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }

        @Test
        void VIP_회원은_상품_금액_합계가_10000원_미만이어도_거절한다() {
            Coupon coupon = 쿠폰(aCoupon().freeShipping().build());
            Member vip = 회원(Grade.VIP);
            Product product = 상품(9_000);

            assertThatThrownBy(() -> 한개_주문(vip, product, coupon))
                    .isInstanceOf(BusinessRuleException.class);
        }

        @Test
        void 거절된_주문은_결제_재고_차감_메일이_일어나지_않는다() {
            Coupon coupon = 쿠폰(aCoupon().freeShipping().build());
            Member vip = 회원(Grade.VIP);
            Product product = productRepository.save(aProduct().price(20_000).stock(10).build());

            assertThatThrownBy(() -> 한개_주문(vip, product, coupon));

            assertThat(paymentGateway.payments()).isEmpty();
            assertThat(mailGateway.mails()).isEmpty();
            assertThat(product.getStock()).isEqualTo(10);
        }
    }

    @Nested
    @DisplayName("일요일 할인")
    class SundayDiscount {

        private final OrderService sundayOrderService = orderServiceOn(SUNDAY);

        @Test
        void 일요일에는_배송비를_더한_뒤_1000원을_뺀다() {
            Member member = 회원(Grade.NORMAL);
            Product product = 상품(20_000);

            int total = sundayOrderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

            // 20,000 + 배송비 3,000 - 1,000
            assertThat(total).isEqualTo(22_000);
        }

        @Test
        void 일요일_할인은_VIP_회원에게도_적용된다() {
            Member member = 회원(Grade.VIP);
            Product product = 상품(60_000);

            int total = sundayOrderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

            // 60,000 × 0.9 = 54,000 - 1,000
            assertThat(total).isEqualTo(53_000);
        }
    }

    @Nested
    @DisplayName("여러 상품과 재고")
    class ProductsAndStock {

        @Test
        void 상품_가격과_수량을_곱해_모두_더한다() {
            Member member = 회원(Grade.NORMAL);
            Product shirt = 상품(20_000);
            Product socks = 상품(10_000);

            int total = orderService.order(member.getId(), List.of(shirt.getId(), socks.getId()), List.of(2, 1), null);

            // 20,000 × 2 + 10,000 × 1 = 50,000 → 배송비 없음
            assertThat(total).isEqualTo(50_000);
        }

        @Test
        void 주문하면_주문_수량만큼_재고가_줄어든다() {
            Member member = 회원(Grade.NORMAL);
            Product product = productRepository.save(aProduct().stock(10).build());

            orderService.order(member.getId(), List.of(product.getId()), List.of(3), null);

            assertThat(product.getStock()).isEqualTo(7);
        }

        @Test
        void 재고보다_많이_주문하면_거절하고_결제_재고_차감_메일이_일어나지_않는다() {
            Member member = 회원(Grade.NORMAL);
            Product product = productRepository.save(aProduct().stock(1).build());

            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(2), null))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("재고 부족");

            assertThat(paymentGateway.payments()).isEmpty();
            assertThat(mailGateway.mails()).isEmpty();
            assertThat(product.getStock()).isEqualTo(1);
        }

        @Test
        void 재고와_같은_수량은_주문할_수_있다() {
            Member member = 회원(Grade.NORMAL);
            Product product = productRepository.save(aProduct().stock(2).build());

            orderService.order(member.getId(), List.of(product.getId()), List.of(2), null);

            assertThat(product.getStock()).isZero();
        }
    }

    @Nested
    @DisplayName("결제와 주문 완료 메일")
    class PaymentAndMail {

        @Test
        void 회원_카드로_결제_금액을_결제한다() {
            Member member = memberRepository.save(aMember().cardNo("1111-2222-3333-4444").build());

            int total = 한개_주문(member, 상품(20_000));

            assertThat(paymentGateway.payments()).containsExactly(new Payment("1111-2222-3333-4444", total));
        }

        @Test
        void 회원_이메일로_결제_금액이_담긴_주문_완료_메일을_보낸다() {
            Member member = memberRepository.save(aMember().email("buyer@nextstep.camp").build());

            int total = 한개_주문(member, 상품(20_000));

            assertThat(mailGateway.mails()).containsExactly(new Mail("buyer@nextstep.camp", "주문 완료: " + total));
        }
    }
}
