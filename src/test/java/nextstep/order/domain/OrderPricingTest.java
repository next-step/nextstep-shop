package nextstep.order.domain;

import nextstep.common.domain.Money;
import nextstep.coupon.domain.CouponDiscount;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderPricingTest {

    @Test
    void 할인은_금액을_뺀다() {
        assertThat(new OrderPricing(new Money(10_000), new Money(10_000), false).discount(new Money(3_000)).total()).isEqualTo(new Money(7_000));
    }

    @Test
    void 할인이_금액과_같으면_0원이_된다() {
        assertThat(new OrderPricing(new Money(10_000), new Money(10_000), false).discount(new Money(10_000)).total()).isEqualTo(Money.ZERO);
    }

    @Test
    void 할인이_금액보다_크면_0원까지만_할인한다() {
        assertThat(new OrderPricing(new Money(10_000), new Money(9_000), false).discount(new Money(20_000)).total()).isEqualTo(Money.ZERO);
    }

    @Test
    void 쿠폰_할인_금액을_뺀다() {
        OrderPricing result = new OrderPricing(new Money(60_000), new Money(57_000), false).applyCoupon(new CouponDiscount(new Money(3_000)));

        assertThat(result).isEqualTo(new OrderPricing(new Money(60_000), new Money(54_000), false));
    }

    @Test
    void 쿠폰_할인이_금액보다_크면_0원까지만_할인한다() {
        OrderPricing result = new OrderPricing(new Money(10_000), new Money(10_000), false).applyCoupon(new CouponDiscount(new Money(15_000)));

        assertThat(result.total()).isEqualTo(Money.ZERO);
    }

    @Test
    void 쿠폰_할인이_int_최댓값이어도_0원까지만_할인한다() {
        OrderPricing result = new OrderPricing(new Money(2_000_000_000), new Money(2_000_000_000), false)
                .applyCoupon(new CouponDiscount(new Money(Integer.MAX_VALUE)));

        assertThat(result.total()).isEqualTo(Money.ZERO);
    }

    @Test
    void 쿠폰이_배송비를_면제하면_무료_배송으로_표시한다() {
        OrderPricing result = new OrderPricing(new Money(10_000), new Money(9_500), false).applyCoupon(new CouponDiscount(new Money(0), true));

        assertThat(result).isEqualTo(new OrderPricing(new Money(10_000), new Money(9_500), true));
    }
}
