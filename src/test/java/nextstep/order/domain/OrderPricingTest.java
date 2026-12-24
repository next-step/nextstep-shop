package nextstep.order.domain;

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
    void 큰_금액도_비율_금액이_음수가_되지_않는다() {
        assertThat(new OrderPricing(300_000_000, 300_000_000, false).rateOf(10)).isEqualTo(30_000_000);
    }

    @Test
    void 비율_금액이_int_범위를_넘으면_int_최댓값을_돌려준다() {
        assertThat(new OrderPricing(2_000_000_000, 2_000_000_000, false).rateOf(150)).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    void 비율_금액의_원_단위_미만은_버린다() {
        assertThat(new OrderPricing(1_999, 1_999, false).rateOf(15)).isEqualTo(299);
    }
}
