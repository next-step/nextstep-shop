package nextstep.order.application;

import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.fake.FakeCouponRepository;
import nextstep.fake.FakeEmailSender;
import nextstep.fake.FakeEmailSender.Email;
import nextstep.fake.FakeMemberRepository;
import nextstep.fake.FakePaymentClient;
import nextstep.fake.FakePaymentClient.Payment;
import nextstep.fake.FakeProductRepository;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.product.domain.Product;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
 * 아래 예제를 복사해 Given의 값만 바꿔 가며 케이스를 추가한다.
 */
class OrderServiceTest {

    private final FakeMemberRepository memberRepository = new FakeMemberRepository();
    private final FakeProductRepository productRepository = new FakeProductRepository();
    private final FakeCouponRepository couponRepository = new FakeCouponRepository();
    private final FakePaymentClient paymentClient = new FakePaymentClient();
    private final FakeEmailSender emailSender = new FakeEmailSender();
    private final Clock weekday = fixedClock(LocalDate.of(2026, 12, 14)); // 일요일이 아닌 아무 날
    private final OrderService orderService = new OrderService(memberRepository, productRepository, couponRepository, weekday, paymentClient, emailSender);

    @Nested
    class 등급_할인 {

        @Test
        void 일반_회원은_등급_할인을_받지_않는다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().name("코트").price(60_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 60,000 그대로. 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(60_000);
        }

        @Test
        void 골드_회원은_상품_금액에서_5퍼센트_할인된_금액을_결제한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
            Product product = productRepository.save(aProduct().name("코트").price(60_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 60,000 × 0.95 = 57,000. 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(57_000);
            // 결제와 메일은 FakePaymentClient·FakeEmailSender가 기록만 한다. 지금은 반환값만 검증한다.
        }

        @Test
        void VIP_회원은_상품_금액에서_10퍼센트_할인된_금액을_결제한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.VIP).build());
            Product product = productRepository.save(aProduct().name("코트").price(60_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 60,000 × 0.9 = 54,000. VIP는 배송비 없음
            assertThat(orderMoney).isEqualTo(54_000);
        }

        @Test
        void 등급_할인은_여러_상품의_금액_합계에_적용된다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
            Product shirt = productRepository.save(aProduct().name("셔츠").price(20_000).build());
            Product coat = productRepository.save(aProduct().name("코트").price(40_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(shirt.getId(), coat.getId()), List.of(2, 1), null).total();

            // then
            // (20,000 × 2 + 40,000 × 1) × 0.95 = 80,000 × 0.95 = 76,000. 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(76_000);
        }

        @Test
        void 골드_할인_금액의_원_미만은_버린다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
            Product product = productRepository.save(aProduct().name("코트").price(60_001).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 60,001 × 0.95 = 57,000.95 → 57,000 (int 변환으로 버림). 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(57_000);
        }

        @Test
        void VIP_할인_금액의_원_미만은_버린다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.VIP).build());
            Product product = productRepository.save(aProduct().name("코트").price(60_001).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 60,001 × 0.9 = 54,000.9 → 54,000 (int 변환으로 버림). VIP는 배송비 없음
            assertThat(orderMoney).isEqualTo(54_000);
        }
    }

    @Nested
    class 쿠폰 {

        @Test
        void 정액_쿠폰은_할인_금액만큼_뺀다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(60_000).build());
            Coupon coupon = couponRepository.save(aCoupon().fixedAmount(3_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 60,000 − 3,000 = 57,000. 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(57_000);
        }

        @Test
        void 정액_쿠폰은_등급_할인_뒤의_금액에서_뺀다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
            Product product = productRepository.save(aProduct().price(60_000).build());
            Coupon coupon = couponRepository.save(aCoupon().fixedAmount(3_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 60,000 × 0.95 = 57,000 → 57,000 − 3,000 = 54,000. 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(54_000);
        }

        @Test
        void 정률_쿠폰은_할인율만큼_뺀다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(60_000).build());
            Coupon coupon = couponRepository.save(aCoupon().rate(10).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 60,000 − 60,000 × 10 / 100 = 54,000. 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(54_000);
        }

        @Test
        void 정률_쿠폰은_등급_할인_뒤의_금액에_적용한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
            Product product = productRepository.save(aProduct().price(60_000).build());
            Coupon coupon = couponRepository.save(aCoupon().rate(10).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 60,000 × 0.95 = 57,000 → 57,000 − 5,700 = 51,300. 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(51_300);
        }

        @Test
        void 정률_쿠폰_할인_금액의_원_미만은_버린다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(60_005).build());
            Coupon coupon = couponRepository.save(aCoupon().rate(10).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 60,005 × 10 / 100 = 6,000.5 → 6,000 (정수 나눗셈) → 60,005 − 6,000 = 54,005
            assertThat(orderMoney).isEqualTo(54_005);
        }

        @Test
        void 무료_배송_쿠폰은_배송비를_면제하고_금액은_할인하지_않는다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(20_000).build());
            Coupon coupon = couponRepository.save(aCoupon().freeShipping().build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 20,000. 50,000원 미만이지만 무료 배송이라 배송비 없음
            assertThat(orderMoney).isEqualTo(20_000);
        }

        @Test
        void 무료_배송_쿠폰의_10000원_기준은_등급_할인_전_금액이다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
            Product product = productRepository.save(aProduct().price(10_000).build());
            Coupon coupon = couponRepository.save(aCoupon().freeShipping().build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 할인 전 10,000 ≥ 10,000이라 쿠폰 적용 → 10,000 × 0.95 = 9,500, 배송비 없음
            assertThat(orderMoney).isEqualTo(9_500);
        }

        @Test
        void 상품_금액_합계가_10000원_미만이면_무료_배송_쿠폰이_적용되지_않는다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(9_000).build());
            Coupon coupon = couponRepository.save(aCoupon().freeShipping().build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 할인 전 9,000 < 10,000이라 쿠폰 미적용 → 9,000 + 3,000 = 12,000
            assertThat(orderMoney).isEqualTo(12_000);
        }

        @Test
        void 처리하지_않는_종류의_쿠폰은_무시한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(60_000).build());
            Coupon coupon = couponRepository.save(aCoupon().unknownType(99).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 종류 99는 어느 분기에도 안 걸림 (3단계에서 4가 한도 정률 쿠폰이 되어 99로 바꿈) → 60,000 그대로. 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(60_000);
        }

        @Test
        void VIP_회원이_무료_배송_쿠폰을_쓰면_주문을_거절한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.VIP).build());
            Product product = productRepository.save(aProduct().price(20_000).build());
            Coupon coupon = couponRepository.save(aCoupon().freeShipping().build());

            // when, then
            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }

        @Test
        void VIP_회원은_상품_금액이_10000원_미만이어도_무료_배송_쿠폰을_쓰면_주문을_거절한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.VIP).build());
            Product product = productRepository.save(aProduct().price(9_000).build());
            Coupon coupon = couponRepository.save(aCoupon().freeShipping().build());

            // when, then
            // 금액 기준을 보기 전에 VIP인지부터 확인한다
            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }

        @Test
        void 없는_쿠폰_코드로_주문하면_NullPointerException이_발생한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(20_000).build());

            // when, then
            // 저장소가 null을 돌려주고, null에 applyTo()를 보낸다
            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(1), "NOPE"))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        void 정액_쿠폰_금액이_상품_금액보다_크면_상품_금액만큼만_할인하고_배송비는_붙는다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(9_000).build());
            Coupon coupon = couponRepository.save(aCoupon().fixedAmount(50_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 3단계 버그 수정: 9,000만 할인 → 0 < 50,000 → 0 + 3,000 = 3,000 (이전 동작: −38,000)
            assertThat(orderMoney).isEqualTo(3_000);
        }
    }

    @Nested
    class 배송비 {

        @Test
        void 금액이_50000원_미만이면_배송비_3000원이_붙는다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(20_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 20,000 < 50,000 → 20,000 + 3,000 = 23,000
            assertThat(orderMoney).isEqualTo(23_000);
        }

        @Test
        void 금액이_50000원보다_1원_적으면_배송비가_붙는다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(49_999).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 49,999 < 50,000 → 49,999 + 3,000 = 52,999
            assertThat(orderMoney).isEqualTo(52_999);
        }

        @Test
        void 금액이_정확히_50000원이면_배송비가_없다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(50_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 50,000은 50,000 미만이 아님 → 배송비 없음
            assertThat(orderMoney).isEqualTo(50_000);
        }

        @Test
        void 배송비_기준은_등급_할인_뒤의_금액이다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
            Product product = productRepository.save(aProduct().price(52_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 52,000 × 0.95 = 49,400 < 50,000 → 49,400 + 3,000 = 52,400
            assertThat(orderMoney).isEqualTo(52_400);
        }

        @Test
        void 배송비_기준은_쿠폰_할인_뒤의_금액이다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(50_000).build());
            Coupon coupon = couponRepository.save(aCoupon().fixedAmount(3_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()).total();

            // then
            // 50,000 − 3,000 = 47,000 < 50,000 → 47,000 + 3,000 = 50,000 (쿠폰을 써도 결제 금액이 같다)
            assertThat(orderMoney).isEqualTo(50_000);
        }

        @Test
        void VIP_회원은_금액이_50000원_미만이어도_배송비가_없다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.VIP).build());
            Product product = productRepository.save(aProduct().price(20_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 20,000 × 0.9 = 18,000. VIP는 배송비 없음
            assertThat(orderMoney).isEqualTo(18_000);
        }

        @Test
        void 상품_없이_주문해도_배송비_3000원을_결제한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(), List.of(), null).total();

            // then
            // 상품 금액 0 < 50,000 → 0 + 3,000 = 3,000
            assertThat(orderMoney).isEqualTo(3_000);
        }
    }

    @Nested
    class 일요일 {

        private final Clock sunday = fixedClock(LocalDate.of(2026, 12, 20)); // 일요일
        private final OrderService sundayOrderService = new OrderService(memberRepository, productRepository, couponRepository, sunday, paymentClient, emailSender);

        @Test
        void 일요일에는_1000원을_뺀다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(60_000).build());

            // when
            int orderMoney = sundayOrderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 60,000. 50,000원 이상이라 배송비 없음 → 일요일 60,000 − 1,000 = 59,000
            assertThat(orderMoney).isEqualTo(59_000);
        }

        @Test
        void 일요일_할인은_배송비를_더한_뒤에_뺀다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(20_000).build());

            // when
            int orderMoney = sundayOrderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 20,000 + 3,000 = 23,000 → 일요일 23,000 − 1,000 = 22,000
            assertThat(orderMoney).isEqualTo(22_000);
        }

        @Test
        void 배송비는_일요일_할인_전_금액으로_판단한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(50_500).build());

            // when
            int orderMoney = sundayOrderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 50,500 ≥ 50,000이라 배송비 없음 → 일요일 50,500 − 1,000 = 49,500 (50,000 미만이 돼도 배송비가 붙지 않는다)
            assertThat(orderMoney).isEqualTo(49_500);
        }

        @Test
        void VIP_회원도_일요일_할인을_받는다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.VIP).build());
            Product product = productRepository.save(aProduct().price(20_000).build());

            // when
            int orderMoney = sundayOrderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 20,000 × 0.9 = 18,000. VIP는 배송비 없음 → 일요일 18,000 − 1,000 = 17,000
            assertThat(orderMoney).isEqualTo(17_000);
        }
    }

    @Nested
    class 이상_동작 {

        @Test
        void 같은_상품을_두_줄로_나눠_주문하면_줄마다_재고를_확인해서_재고가_음수가_된다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product shirt = productRepository.save(aProduct().name("셔츠").price(20_000).stock(10).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(shirt.getId(), shirt.getId()), List.of(6, 6), null).total();

            // then
            // 줄마다 재고 10 ≥ 6을 따로 확인해서 통과 → 20,000 × 6 + 20,000 × 6 = 240,000. 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(240_000);
            // 10 − 6 − 6 = −2
            assertThat(shirt.getStock()).isEqualTo(-2);
        }
    }

    @Nested
    class 재고 {

        @Test
        void 주문이_성공하면_상품별로_주문_수량만큼_재고를_차감한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product shirt = productRepository.save(aProduct().name("셔츠").price(20_000).stock(10).build());
            Product coat = productRepository.save(aProduct().name("코트").price(40_000).stock(5).build());

            // when
            orderService.order(member.getId(), List.of(shirt.getId(), coat.getId()), List.of(2, 1), null);

            // then
            // 셔츠 10 − 2 = 8, 코트 5 − 1 = 4
            assertThat(shirt.getStock()).isEqualTo(8);
            assertThat(coat.getStock()).isEqualTo(4);
        }

        @Test
        void 재고와_주문_수량이_같으면_주문할_수_있다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product shirt = productRepository.save(aProduct().name("셔츠").price(20_000).stock(3).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(shirt.getId()), List.of(3), null).total();

            // then
            // 재고 3 < 주문 3이 아니라 통과 → 20,000 × 3 = 60,000. 50,000원 이상이라 배송비 없음
            assertThat(orderMoney).isEqualTo(60_000);
            assertThat(shirt.getStock()).isZero();
        }

        @Test
        void 재고가_주문_수량보다_적으면_재고_부족_예외가_발생한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product shirt = productRepository.save(aProduct().name("셔츠").price(20_000).stock(3).build());

            // when, then
            // BusinessRuleException이 아닌 RuntimeException이라 API에서는 400이 아니라 500이 된다
            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(shirt.getId()), List.of(4), null))
                    .isExactlyInstanceOf(RuntimeException.class)
                    .hasMessage("재고 부족");
        }

        @Test
        void 상품_하나라도_재고가_부족하면_어느_상품의_재고도_차감하지_않는다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product shirt = productRepository.save(aProduct().name("셔츠").price(20_000).stock(10).build());
            Product coat = productRepository.save(aProduct().name("코트").price(40_000).stock(1).build());

            // when
            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(shirt.getId(), coat.getId()), List.of(2, 2), null))
                    .hasMessage("재고 부족");

            // then
            // 재고 확인이 모두 끝난 뒤에 차감하므로, 앞 상품(셔츠)도 그대로다
            assertThat(shirt.getStock()).isEqualTo(10);
            assertThat(coat.getStock()).isEqualTo(1);
        }
    }

    @Nested
    class 부수_효과 {

        @Test
        void 주문이_성공하면_회원_카드로_결제_금액만큼_한_번_결제한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).cardNo("1111-2222-3333-4444").build());
            Product product = productRepository.save(aProduct().price(20_000).build());

            // when
            int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null).total();

            // then
            // 20,000 + 3,000 = 23,000을 반환하고, 같은 금액으로 결제한다
            assertThat(orderMoney).isEqualTo(23_000);
            assertThat(paymentClient.payments()).containsExactly(new Payment("1111-2222-3333-4444", 23_000));
        }

        @Test
        void 주문이_성공하면_회원_이메일로_주문_완료_메일을_한_번_보낸다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).email("buyer@nextstep.camp").build());
            Product product = productRepository.save(aProduct().price(20_000).build());

            // when
            orderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

            // then
            assertThat(emailSender.emails()).containsExactly(new Email("buyer@nextstep.camp", "주문 완료: 23000"));
        }

        @Test
        void 일요일에는_일요일_할인_뒤의_금액으로_결제하고_메일을_보낸다() {
            // given
            Clock sunday = fixedClock(LocalDate.of(2026, 12, 20)); // 일요일
            OrderService sundayOrderService = new OrderService(memberRepository, productRepository, couponRepository, sunday, paymentClient, emailSender);
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).cardNo("1111-2222-3333-4444").email("buyer@nextstep.camp").build());
            Product product = productRepository.save(aProduct().price(20_000).build());

            // when
            sundayOrderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

            // then
            // 20,000 + 3,000 − 1,000 = 22,000
            assertThat(paymentClient.payments()).containsExactly(new Payment("1111-2222-3333-4444", 22_000));
            assertThat(emailSender.emails()).containsExactly(new Email("buyer@nextstep.camp", "주문 완료: 22000"));
        }

        @Test
        void VIP_회원의_무료_배송_쿠폰_주문이_거절되면_결제_메일_재고_차감이_없다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.VIP).build());
            Product product = productRepository.save(aProduct().price(20_000).stock(10).build());
            Coupon coupon = couponRepository.save(aCoupon().freeShipping().build());

            // when
            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()))
                    .isInstanceOf(BusinessRuleException.class);

            // then
            assertThat(paymentClient.payments()).isEmpty();
            assertThat(emailSender.emails()).isEmpty();
            assertThat(product.getStock()).isEqualTo(10);
        }

        @Test
        void 재고가_부족하면_결제와_메일이_없다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(20_000).stock(3).build());

            // when
            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(4), null))
                    .hasMessage("재고 부족");

            // then
            assertThat(paymentClient.payments()).isEmpty();
            assertThat(emailSender.emails()).isEmpty();
        }

        @Test
        void 없는_쿠폰_코드로_주문하면_결제_메일_재고_차감이_없다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(20_000).stock(10).build());

            // when
            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(1), "NOPE"))
                    .isInstanceOf(NullPointerException.class);

            // then
            assertThat(paymentClient.payments()).isEmpty();
            assertThat(emailSender.emails()).isEmpty();
            assertThat(product.getStock()).isEqualTo(10);
        }
    }

    @Nested
    class 포인트_적립 {

        @Test
        void 주문이_성공하면_적립_포인트를_돌려주고_회원의_보유_포인트에_더한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
            Product product = productRepository.save(aProduct().price(60_000).build());

            // when
            OrderResult result = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

            // then
            // 60,000 × 0.95 = 57,000 (배송비 없음) → 57,000 × 2% = 1,140
            assertThat(result.earnedPoint()).isEqualTo(1_140);
            assertThat(member.getPoint()).isEqualTo(1_140);
        }

        @Test
        void 주문이_실패하면_적립하지_않는다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
            Product product = productRepository.save(aProduct().price(20_000).stock(3).build());

            // when
            assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(4), null))
                    .hasMessage("재고 부족");

            // then
            assertThat(member.getPoint()).isZero();
        }
    }

    @Nested
    class 포인트_사용 {

        @Test
        void 포인트를_쓰면_남은_금액만_카드로_결제하고_보유_포인트를_뺀_뒤_적립한다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.GOLD).point(10_000).build());
            Product product = productRepository.save(aProduct().price(60_000).build());

            // when
            OrderResult result = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null, 5_000);

            // then
            // 57,000 − 5,000 = 52,000 → 52,000 × 2% = 1,040 / 10,000 − 5,000 + 1,040 = 6,040
            assertThat(result).isEqualTo(new OrderResult(52_000, 5_000, 1_040));
            assertThat(paymentClient.payments()).containsExactly(new Payment(member.getCardNo(), 52_000));
            assertThat(member.getPoint()).isEqualTo(6_040);
        }

        @Test
        void 쿠폰과_함께_쓰면_쿠폰을_먼저_적용하고_포인트는_마지막에_뺀다() {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).point(5_000).build());
            Product product = productRepository.save(aProduct().price(30_000).build());
            Coupon coupon = couponRepository.save(aCoupon().rate(10).build());

            // when
            OrderResult result = orderService.order(
                    member.getId(), List.of(product.getId()), List.of(1), coupon.getCode(), 5_000);

            // then
            // 30,000 × 90% = 27,000 + 배송비 3,000 − 5,000 = 25,000 → (25,000 − 3,000) × 1% = 220
            assertThat(result).isEqualTo(new OrderResult(25_000, 5_000, 220));
        }
    }

    @Nested
    class 포인트_사용_조건을_어긴_주문 {

        @ParameterizedTest(name = "보유 {0}, 사용 {1}")
        @CsvSource({
                "2000, 3000",   // 보유 포인트보다 많음
                "2000, 150",    // 100포인트 단위가 아님
                "50000, 33100", // 결제 금액 33,000보다 많음
                "2000, -100"    // 음수
        })
        void 결제_메일_재고_차감_포인트_변경이_없다(int point, int usePoint) {
            // given
            Member member = memberRepository.save(aMember().grade(Grade.NORMAL).point(point).build());
            Product product = productRepository.save(aProduct().price(30_000).stock(10).build());

            // when
            assertThatThrownBy(() -> orderService.order(
                    member.getId(), List.of(product.getId()), List.of(1), null, usePoint))
                    .isInstanceOf(BusinessRuleException.class);

            // then
            assertThat(paymentClient.payments()).isEmpty();
            assertThat(emailSender.emails()).isEmpty();
            assertThat(product.getStock()).isEqualTo(10);
            assertThat(member.getPoint()).isEqualTo(point);
        }
    }

    private static Clock fixedClock(LocalDate date) {
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(date.atStartOfDay(zone).toInstant(), zone);
    }
}
