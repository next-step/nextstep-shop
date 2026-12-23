package nextstep.order.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Point;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderAmountTest {

    private static final LocalDate SUNDAY = LocalDate.of(2026, 12, 20);
    private static final LocalDate WEEKDAY = LocalDate.of(2026, 12, 14);

    @Test
    void 처음_금액은_할인_전_상품_금액이다() {
        assertThat(new OrderAmount(60_000).amount()).isEqualTo(60_000);
    }

    @Test
    void 등급_할인을_적용한다() {
        assertThat(new OrderAmount(60_000).discountByGrade(Grade.GOLD).amount()).isEqualTo(57_000);
    }

    @Nested
    class 할인 {

        @Test
        void 정액만큼_뺀다() {
            assertThat(new OrderAmount(20_000).minus(3_000).amount()).isEqualTo(17_000);
        }

        @Test
        void 할인이_금액보다_크면_금액만큼만_빼서_0원이_된다() {
            assertThat(new OrderAmount(5_000).minus(10_000).amount()).isZero();
        }

        @Test
        void 할인이_금액과_같으면_0원이_된다() {
            assertThat(new OrderAmount(5_000).minus(5_000).amount()).isZero();
        }

        @Test
        void 할인율이_100퍼센트를_넘어도_금액만큼만_뺀다() {
            assertThat(new OrderAmount(9_000).discountByRate(150).amount()).isZero();
        }

        @Test
        void 할인율만큼_빼고_할인_금액의_원_미만은_버린다() {
            // 10,005 × 10 / 100 = 1,000 (정수 나눗셈) → 10,005 − 1,000 = 9,005
            assertThat(new OrderAmount(10_005).discountByRate(10).amount()).isEqualTo(9_005);
        }
    }

    @Nested
    class 한도가_있는_정률_할인 {

        @Test
        void 할인_금액이_한도_미만이면_비율만큼_뺀다() {
            // 30,000 × 20% = 6,000 < 10,000
            assertThat(new OrderAmount(30_000).discountByRate(20, 10_000).amount()).isEqualTo(24_000);
        }

        @Test
        void 할인_금액이_한도와_같으면_한도만큼_뺀다() {
            // 50,000 × 20% = 10,000
            assertThat(new OrderAmount(50_000).discountByRate(20, 10_000).amount()).isEqualTo(40_000);
        }

        @Test
        void 할인_금액이_한도를_넘으면_한도까지만_뺀다() {
            // 57,000 × 20% = 11,400 > 10,000
            assertThat(new OrderAmount(57_000).discountByRate(20, 10_000).amount()).isEqualTo(47_000);
        }

        @Test
        void 할인_금액의_원_미만은_버린다() {
            // 10,005 × 20 / 100 = 2,001 (정수 나눗셈) → 8,004
            assertThat(new OrderAmount(10_005).discountByRate(20, 10_000).amount()).isEqualTo(8_004);
        }
    }

    @Nested
    class 배송비 {

        @Test
        void 금액이_50000원_미만이면_3000원을_더한다() {
            assertThat(new OrderAmount(49_999).addShippingFee(Grade.NORMAL).amount()).isEqualTo(52_999);
        }

        @Test
        void 금액이_50000원이면_더하지_않는다() {
            assertThat(new OrderAmount(50_000).addShippingFee(Grade.NORMAL).amount()).isEqualTo(50_000);
        }

        @Test
        void 배송비가_면제되는_등급이면_더하지_않는다() {
            assertThat(new OrderAmount(20_000).addShippingFee(Grade.VIP).amount()).isEqualTo(20_000);
        }

        @Test
        void 기준은_할인_뒤의_금액이다() {
            OrderAmount orderAmount = new OrderAmount(50_000).minus(1_000);

            assertThat(orderAmount.addShippingFee(Grade.NORMAL).amount()).isEqualTo(52_000);
        }

        @Test
        void 할인_전_상품_금액이_무료_배송_기준_이상이면_무료_배송이라_더하지_않는다() {
            OrderAmount orderAmount = new OrderAmount(10_000).freeShippingFrom(10_000);

            assertThat(orderAmount.addShippingFee(Grade.NORMAL).amount()).isEqualTo(10_000);
        }

        @Test
        void 할인_전_상품_금액이_무료_배송_기준_미만이면_배송비를_더한다() {
            OrderAmount orderAmount = new OrderAmount(9_999).freeShippingFrom(10_000);

            assertThat(orderAmount.addShippingFee(Grade.NORMAL).amount()).isEqualTo(12_999);
        }

        @Test
        void 무료_배송_기준은_등급_할인_전_금액으로_판단한다() {
            // 10,500 × 0.95 = 9,975지만 할인 전 10,500 ≥ 10,000이라 무료 배송
            OrderAmount orderAmount = new OrderAmount(10_500).discountByGrade(Grade.GOLD).freeShippingFrom(10_000);

            assertThat(orderAmount.addShippingFee(Grade.GOLD).amount()).isEqualTo(9_975);
        }
    }

    @Nested
    class 일요일 {

        @Test
        void 일요일이면_1000원을_뺀다() {
            assertThat(new OrderAmount(60_000).discountOnSunday(SUNDAY).amount()).isEqualTo(59_000);
        }

        @Test
        void 일요일_할인_뒤에도_0원보다_작아지지_않는다() {
            assertThat(new OrderAmount(450).discountOnSunday(SUNDAY).amount()).isZero();
        }

        @Test
        void 일요일이_아니면_빼지_않는다() {
            assertThat(new OrderAmount(60_000).discountOnSunday(WEEKDAY).amount()).isEqualTo(60_000);
        }
    }

    @Nested
    class 적립_대상_금액 {

        @Test
        void 배송비가_붙었으면_배송비를_뺀_금액이다() {
            assertThat(new OrderAmount(30_000).addShippingFee(Grade.NORMAL).earningAmount()).isEqualTo(30_000);
        }

        @Test
        void 배송비가_없으면_지금_금액이다() {
            assertThat(new OrderAmount(50_000).addShippingFee(Grade.NORMAL).earningAmount()).isEqualTo(50_000);
        }

        @Test
        void 배송비가_붙은_뒤_일요일_할인도_뺀다() {
            // 30,000 + 3,000 − 1,000 = 32,000 → 32,000 − 3,000 = 29,000
            OrderAmount orderAmount = new OrderAmount(30_000).addShippingFee(Grade.NORMAL).discountOnSunday(SUNDAY);

            assertThat(orderAmount.earningAmount()).isEqualTo(29_000);
        }

        @Test
        void 지금_금액이_배송비보다_작으면_0원이다() {
            // 0 + 3,000 − 1,000 = 2,000 → 2,000 − 3,000 = −1,000 → 0
            OrderAmount orderAmount = new OrderAmount(0).addShippingFee(Grade.NORMAL).discountOnSunday(SUNDAY);

            assertThat(orderAmount.earningAmount()).isZero();
        }
    }

    @Nested
    class 포인트_사용 {

        @Test
        void 사용한_포인트만큼_뺀다() {
            assertThat(new OrderAmount(18_000).usePoint(new Point(3_000)).amount()).isEqualTo(15_000);
        }

        @Test
        void 지금_금액과_같은_포인트를_쓰면_0원이_된다() {
            assertThat(new OrderAmount(18_000).usePoint(new Point(18_000)).amount()).isZero();
        }

        @Test
        void 지금_금액보다_많은_포인트는_쓸_수_없다() {
            assertThatThrownBy(() -> new OrderAmount(18_000).usePoint(new Point(18_100)))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("결제 금액보다 많은 포인트를 사용할 수 없습니다.");
        }

        @Test
        void 포인트로_결제한_금액은_적립_대상이_아니다() {
            // 30,000 + 3,000 − 5,000 = 28,000 → 28,000 − 3,000 = 25,000
            OrderAmount orderAmount = new OrderAmount(30_000).addShippingFee(Grade.NORMAL).usePoint(new Point(5_000));

            assertThat(orderAmount.earningAmount()).isEqualTo(25_000);
        }

        @Test
        void 배송비까지_포인트로_결제하면_적립_대상_금액은_0원이다() {
            // 10,000 + 3,000 − 12,000 = 1,000 → 1,000 − 3,000 = −2,000 → 0
            OrderAmount orderAmount = new OrderAmount(10_000).addShippingFee(Grade.NORMAL).usePoint(new Point(12_000));

            assertThat(orderAmount.earningAmount()).isZero();
        }
    }
}
