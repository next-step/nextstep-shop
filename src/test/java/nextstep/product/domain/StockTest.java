package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StockTest {

    @Test
    void 재고는_0개여도_된다() {
        assertThatCode(() -> new Stock(0)).doesNotThrowAnyException();
    }

    @Test
    void 재고가_음수이면_거절한다() {
        assertThatThrownBy(() -> new Stock(-1))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 재고는 0개 이상이어야 합니다.");
    }

    @Test
    void 재고와_같은_수량은_주문할_수_있다() {
        assertThatCode(() -> new Stock(2).checkAvailable(new Quantity(2))).doesNotThrowAnyException();
    }

    @Test
    void 재고보다_1개_많은_수량은_재고_부족으로_거절한다() {
        assertThatThrownBy(() -> new Stock(2).checkAvailable(new Quantity(3)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("재고가 부족합니다.");
    }

    @Test
    void 재고를_차감하면_남은_재고를_돌려준다() {
        assertThat(new Stock(5).decrease(new Quantity(3))).isEqualTo(new Stock(2));
    }

    @Test
    void 재고와_같은_수량을_차감하면_재고가_0이_된다() {
        assertThat(new Stock(2).decrease(new Quantity(2))).isEqualTo(new Stock(0));
    }

    @Test
    void 재고보다_많이_차감하면_재고_부족으로_거절한다() {
        assertThatThrownBy(() -> new Stock(2).decrease(new Quantity(3)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("재고가 부족합니다.");
    }
}
