package nextstep.product.domain;

import nextstep.common.domain.Quantity;
import org.junit.jupiter.api.Test;

import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;

class ProductTest {

    @Test
    void 재고가_주문_수량_이상이면_재고가_있다() {
        Product product = aProduct().stock(2).build();

        assertThat(product.hasStock(new Quantity(2))).isTrue();
        assertThat(product.hasStock(new Quantity(3))).isFalse();
    }

    @Test
    void 재고를_수량만큼_줄인다() {
        Product product = aProduct().stock(10).build();

        product.decreaseStock(new Quantity(3));

        assertThat(product.hasStock(new Quantity(7))).isTrue();
        assertThat(product.hasStock(new Quantity(8))).isFalse();
    }
}
