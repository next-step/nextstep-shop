package nextstep.order.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;
import nextstep.point.domain.PointUsage;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderAmountTest {

    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 12, 16);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 12, 20);

    @Test
    void 처음에는_결제_금액이_상품_금액_합계와_같다() {
        assertThat(new OrderAmount(new Money(20_000))).isEqualTo(new OrderAmount(20_000, 20_000));
    }

    @Test
    void 할인해도_상품_금액_합계는_그대로다() {
        OrderAmount amount = new OrderAmount(10_000, 10_000);

        OrderAmount discounted = amount.discountBy(Grade.GOLD);

        assertThat(discounted).isEqualTo(new OrderAmount(10_000, 9_500));
        assertThat(discounted.isProductTotalLessThan(new Money(10_000))).isFalse();
    }

    @Nested
    class 할인_금액 {

        @Test
        void 할인_금액이_결제_금액보다_작으면_그만큼_뺀다() {
            OrderAmount amount = new OrderAmount(30_000, 30_000);

            assertThat(amount.discount(new Money(5_000))).isEqualTo(new OrderAmount(30_000, 25_000));
        }

        @Test
        void 할인_금액이_결제_금액보다_크면_결제_금액까지만_빼서_0원이_된다() {
            OrderAmount amount = new OrderAmount(10_000, 9_000);

            assertThat(amount.discount(new Money(20_000))).isEqualTo(new OrderAmount(10_000, 0));
        }

        @Test
        void 할인율이_100퍼센트를_넘어도_결제_금액까지만_빼서_0원이_된다() {
            OrderAmount amount = new OrderAmount(10_000, 10_000);

            assertThat(amount.percentOff(150)).isEqualTo(new OrderAmount(10_000, 0));
        }
    }

    @Nested
    class 할인_한도가_있는_정률_할인 {

        private final Money 한도 = new Money(10_000);

        @Test
        void 할인액이_한도보다_적으면_할인율만큼_뺀다() {
            OrderAmount amount = new OrderAmount(30_000, 30_000);

            // 30,000 × 20% = 6,000
            assertThat(amount.percentOff(20, 한도).payment()).isEqualTo(new Money(24_000));
        }

        @Test
        void 할인액이_한도와_같으면_한도만큼_뺀다() {
            OrderAmount amount = new OrderAmount(50_000, 50_000);

            // 50,000 × 20% = 10,000
            assertThat(amount.percentOff(20, 한도).payment()).isEqualTo(new Money(40_000));
        }

        @Test
        void 할인액이_한도보다_많으면_한도만큼만_뺀다() {
            OrderAmount amount = new OrderAmount(60_000, 57_000);

            // 57,000 × 20% = 11,400 → 한도 10,000
            assertThat(amount.percentOff(20, 한도).payment()).isEqualTo(new Money(47_000));
        }

        @Test
        void 할인액의_원_미만은_버린다() {
            OrderAmount amount = new OrderAmount(12_345, 12_345);

            // 12,345 × 10% = 1,234.5 → 1,234
            assertThat(amount.percentOff(10, 한도).payment()).isEqualTo(new Money(11_111));
        }
    }

    @Nested
    class 배송비 {

        @Test
        void 결제_금액이_50000원_미만이면_3000원을_붙인다() {
            OrderAmount amount = new OrderAmount(49_999, 49_999);

            assertThat(amount.withShippingFee(Grade.NORMAL).payment()).isEqualTo(new Money(52_999));
        }

        @Test
        void 결제_금액이_50000원_이상이면_붙이지_않는다() {
            OrderAmount amount = new OrderAmount(50_000, 50_000);

            assertThat(amount.withShippingFee(Grade.NORMAL).payment()).isEqualTo(new Money(50_000));
        }

        @Test
        void 배송비가_면제되는_등급이면_붙이지_않는다() {
            OrderAmount amount = new OrderAmount(20_000, 20_000);

            assertThat(amount.withShippingFee(Grade.VIP).payment()).isEqualTo(new Money(20_000));
        }

        @Test
        void 무료_배송이면_붙이지_않는다() {
            OrderAmount amount = new OrderAmount(20_000, 20_000, Shipping.FREE);

            assertThat(amount.withShippingFee(Grade.NORMAL).payment()).isEqualTo(new Money(20_000));
        }
    }

    @Nested
    class 배송_상태 {

        @Test
        void 무료_배송이면_배송비_단계를_지나도_적립_대상_금액에서_뺄_배송비가_없다() {
            OrderAmount amount = new OrderAmount(20_000, 20_000, Shipping.FREE);

            assertThat(amount.withShippingFee(Grade.NORMAL).pointEarnableAmount()).isEqualTo(new Money(20_000));
        }

        @Test
        void 배송비를_붙인_뒤에는_무료_배송으로_바꿀_수_없다() {
            OrderAmount charged = new OrderAmount(20_000, 20_000).withShippingFee(Grade.NORMAL);

            assertThatThrownBy(charged::freeShipping)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("배송비를 붙인 뒤에는 무료 배송으로 바꿀 수 없습니다.");
        }

        @Test
        void 배송비는_한_번만_붙는다() {
            OrderAmount amount = new OrderAmount(20_000, 20_000);

            // 20,000 + 3,000. 다시 배송비 단계를 지나도 23,000은 50,000 미만이지만 더 붙지 않는다
            assertThat(amount.withShippingFee(Grade.NORMAL).withShippingFee(Grade.NORMAL).payment())
                    .isEqualTo(new Money(23_000));
        }
    }

    @Nested
    class 일요일_할인 {

        @Test
        void 일요일이면_1000원을_뺀다() {
            OrderAmount amount = new OrderAmount(20_000, 23_000);

            assertThat(amount.withSundayDiscount(SUNDAY).payment()).isEqualTo(new Money(22_000));
        }

        @Test
        void 결제_금액이_1000원보다_적으면_0원이_된다() {
            OrderAmount amount = new OrderAmount(500, 450);

            assertThat(amount.withSundayDiscount(SUNDAY).payment()).isEqualTo(Money.ZERO);
        }

        @Test
        void 일요일이_아니면_그대로다() {
            OrderAmount amount = new OrderAmount(20_000, 23_000);

            assertThat(amount.withSundayDiscount(WEDNESDAY).payment()).isEqualTo(new Money(23_000));
        }
    }

    @Nested
    class 포인트_사용 {

        @Test
        void 사용한_포인트만큼_결제_금액에서_뺀다() {
            OrderAmount amount = new OrderAmount(60_000, 57_000);

            assertThat(amount.usePoint(new PointUsage(5_000)).payment()).isEqualTo(new Money(52_000));
        }

        @Test
        void 결제_금액과_같은_포인트를_사용하면_0원이다() {
            OrderAmount amount = new OrderAmount(20_000, 18_000);

            assertThat(amount.usePoint(new PointUsage(18_000)).payment()).isEqualTo(Money.ZERO);
        }

        @Test
        void 결제_금액보다_많은_포인트를_사용하면_실패한다() {
            OrderAmount amount = new OrderAmount(20_000, 18_000);

            assertThatThrownBy(() -> amount.usePoint(new PointUsage(18_100)))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("결제 금액보다 많은 포인트를 사용할 수 없습니다.");
        }

        @Test
        void 포인트로_결제한_금액은_적립_대상_금액에서도_빠진다() {
            OrderAmount amount = new OrderAmount(30_000, 30_000);

            // 30,000 + 배송비 3,000 - 포인트 1,000 = 32,000 → 32,000 - 배송비 3,000
            assertThat(amount.withShippingFee(Grade.NORMAL).usePoint(new PointUsage(1_000)).pointEarnableAmount())
                    .isEqualTo(new Money(29_000));
        }
    }

    @Nested
    class 포인트_적립_대상_금액 {

        @Test
        void 배송비가_붙지_않았으면_결제_금액_그대로다() {
            OrderAmount amount = new OrderAmount(60_000, 57_000);

            assertThat(amount.withShippingFee(Grade.GOLD).pointEarnableAmount()).isEqualTo(new Money(57_000));
        }

        @Test
        void 배송비가_붙었으면_결제_금액에서_배송비를_뺀다() {
            OrderAmount amount = new OrderAmount(30_000, 30_000);

            // 30,000 + 배송비 3,000 = 33,000 → 33,000 - 3,000
            assertThat(amount.withShippingFee(Grade.NORMAL).pointEarnableAmount()).isEqualTo(new Money(30_000));
        }

        @Test
        void 일요일_할인은_적립_대상_금액에서도_빠진다() {
            OrderAmount amount = new OrderAmount(20_000, 20_000);

            // 20,000 + 배송비 3,000 - 일요일 1,000 = 22,000 → 22,000 - 3,000
            assertThat(amount.withShippingFee(Grade.NORMAL).withSundayDiscount(SUNDAY).pointEarnableAmount())
                    .isEqualTo(new Money(19_000));
        }

        @Test
        void 결제_금액이_배송비보다_적으면_0원이다() {
            OrderAmount amount = new OrderAmount(10_000, 0);

            // 0 + 배송비 3,000 - 일요일 1,000 = 2,000 → 2,000 - 3,000은 0원보다 작으므로 0원
            assertThat(amount.withShippingFee(Grade.NORMAL).withSundayDiscount(SUNDAY).pointEarnableAmount())
                    .isEqualTo(Money.ZERO);
        }
    }
}
