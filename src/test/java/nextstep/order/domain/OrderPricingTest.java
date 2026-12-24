package nextstep.order.domain;

import nextstep.coupon.domain.CouponDiscount;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderPricingTest {

    @Test
    void 할인은_금액을_뺀다() {
        assertThat(new OrderPricing(10_000, 10_000, false).discount(3_000).total()).isEqualTo(7_000);
    }

    @Test
    void 할인이_금액과_같으면_0원이_된다() {
        assertThat(new OrderPricing(10_000, 10_000, false).discount(10_000).total()).isZero();
    }

    @Test
    void 할인이_금액보다_크면_0원까지만_할인한다() {
        assertThat(new OrderPricing(10_000, 9_000, false).discount(20_000).total()).isZero();
    }

    @Test
    void 음수_할인은_결제_금액을_늘리지_않고_거부한다() {
        OrderPricing pricing = new OrderPricing(10_000, 10_000, false);

        assertThatThrownBy(() -> pricing.discount(-5_000)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 쿠폰_할인_금액을_뺀다() {
        OrderPricing result = new OrderPricing(60_000, 57_000, false).applyCoupon(new CouponDiscount(3_000));

        assertThat(result).isEqualTo(new OrderPricing(60_000, 54_000, false));
    }

    @Test
    void 쿠폰_할인이_금액보다_크면_0원까지만_할인한다() {
        OrderPricing result = new OrderPricing(10_000, 10_000, false).applyCoupon(new CouponDiscount(15_000));

        assertThat(result.total()).isZero();
    }

    @Test
    void 쿠폰_할인이_int_최댓값이어도_0원까지만_할인한다() {
        OrderPricing result = new OrderPricing(2_000_000_000, 2_000_000_000, false)
                .applyCoupon(new CouponDiscount(Integer.MAX_VALUE));

        assertThat(result.total()).isZero();
    }

    @Test
    void 쿠폰이_배송비를_면제하면_무료_배송으로_표시한다() {
        OrderPricing result = new OrderPricing(10_000, 9_500, false).applyCoupon(new CouponDiscount(0, true));

        assertThat(result).isEqualTo(new OrderPricing(10_000, 9_500, true));
    }

    @Test
    void 쿠폰_할인_금액이_음수이면_거부한다() {
        OrderPricing pricing = new OrderPricing(10_000, 10_000, false);

        assertThatThrownBy(() -> pricing.applyCoupon(new CouponDiscount(-5_000)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
