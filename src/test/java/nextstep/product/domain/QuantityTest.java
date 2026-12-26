package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuantityTest {

    @Test
    void 수량은_1개_이상이면_만들_수_있다() {
        assertThat(new Quantity(1).count()).isEqualTo(1);
    }

    @Test
    void 수량이_0개이면_만들_수_없다() {
        assertThatThrownBy(() -> new Quantity(0))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("수량은 1개 이상이어야 합니다.");
    }

    @Test
    void 수량이_음수이면_만들_수_없다() {
        assertThatThrownBy(() -> new Quantity(-1))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("수량은 1개 이상이어야 합니다.");
    }
}
