package nextstep.order.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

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
    void 비율_금액의_원_단위_미만은_버린다() {
        assertThat(new OrderPricing(1_999, 1_999, false).rateOf(15)).isEqualTo(299);
    }
}
