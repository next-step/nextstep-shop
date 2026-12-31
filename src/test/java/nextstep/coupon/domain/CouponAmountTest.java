package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponAmountTest {

    @Test
    void 할인_금액은_0원이어도_된다() {
        assertThatCode(() -> new CouponAmount(0)).doesNotThrowAnyException();
    }

    @Test
    void 할인_금액이_음수이면_거절한다() {
        assertThatThrownBy(() -> new CouponAmount(-1))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("쿠폰 할인 금액은 0원 이상이어야 합니다.");
    }
}
