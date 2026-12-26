package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DiscountRateTest {

    @Test
    void 할인율에_해당하는_금액의_원_단위_미만은_버린다() {
        // 1,999 × 15% = 299.85 → 299
        assertThat(new DiscountRate(15).amountOf(new Money(1_999))).isEqualTo(new Money(299));
    }

    @Test
    void 큰_금액도_할인_금액이_음수가_되지_않는다() {
        assertThat(new DiscountRate(10).amountOf(new Money(300_000_000))).isEqualTo(new Money(30_000_000));
    }

    @Test
    void 할인_금액이_int_범위를_넘으면_int_최댓값을_돌려준다() {
        assertThat(new DiscountRate(150).amountOf(new Money(2_000_000_000))).isEqualTo(new Money(Integer.MAX_VALUE));
    }
}
