package nextstep.product.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Test
    void 재고와_주문_수량이_같으면_재고_확인을_통과한다() {
        Product product = new Product("코트", 10_000, 3);

        assertThatCode(() -> product.validateStock(3)).doesNotThrowAnyException();
    }

    @Test
    void 재고가_주문_수량보다_적으면_재고_부족_예외가_발생한다() {
        Product product = new Product("코트", 10_000, 3);

        assertThatThrownBy(() -> product.validateStock(4))
                .isExactlyInstanceOf(RuntimeException.class)
                .hasMessage("재고 부족");
    }

    @Test
    void 주문_금액은_가격에_수량을_곱한_값이다() {
        Product product = new Product("코트", 10_000, 3);

        assertThat(product.priceOf(3)).isEqualTo(30_000);
    }

    @Test
    void 재고를_차감하면_수량만큼_줄어든다() {
        Product product = new Product("코트", 10_000, 3);

        product.decreaseStock(2);

        assertThat(product.getStock()).isEqualTo(1);
    }

    @Test
    void 재고_차감은_재고를_확인하지_않아_음수가_될_수_있다() {
        Product product = new Product("코트", 10_000, 1);

        product.decreaseStock(2);

        assertThat(product.getStock()).isEqualTo(-1);
    }
}
