package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
    void 할인율이_100퍼센트면_int_최댓값_금액도_넘치지_않고_전액을_할인한다() {
        assertThat(new DiscountRate(100).amountOf(new Money(Integer.MAX_VALUE))).isEqualTo(new Money(Integer.MAX_VALUE));
    }

    @Test
    void 할인율이_0퍼센트_미만이면_거절한다() {
        assertThatThrownBy(() -> new DiscountRate(-1))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("쿠폰 할인율은 0% 이상이어야 합니다.");
    }

    @Test
    void 할인율이_100퍼센트를_넘으면_거절한다() {
        assertThatThrownBy(() -> new DiscountRate(101))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("쿠폰 할인율은 100% 이하여야 합니다.");
    }
}
