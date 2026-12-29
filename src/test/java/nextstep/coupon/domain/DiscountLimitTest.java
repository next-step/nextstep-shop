package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiscountLimitTest {

    @Test
    void 할인_한도가_0원이면_한도가_없다() {
        assertThat(new DiscountLimit(0).isNone()).isTrue();
        assertThat(new DiscountLimit(1).isNone()).isFalse();
    }

    @Test
    void 할인_한도가_음수이면_거절한다() {
        assertThatThrownBy(() -> new DiscountLimit(-1))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("쿠폰 할인 한도는 0원 이상이어야 합니다.");
    }
}
