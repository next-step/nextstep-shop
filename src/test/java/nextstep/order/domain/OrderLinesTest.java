package nextstep.order.domain;

import nextstep.product.domain.Product;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderLinesTest {

    @Test
    void 상품_금액_합계는_줄마다_가격에_수량을_곱해_더한_값이다() {
        OrderLines orderLines = new OrderLines(List.of(
                new OrderLine(new Product("코트", 20_000, 10), 2),
                new OrderLine(new Product("모자", 5_000, 10), 3)));

        // 20,000 × 2 + 5,000 × 3 = 55,000
        assertThat(orderLines.totalPrice()).isEqualTo(55_000);
    }

    @Test
    void 주문_줄이_없으면_상품_금액_합계는_0이다() {
        OrderLines orderLines = new OrderLines(List.of());

        assertThat(orderLines.totalPrice()).isZero();
    }

    @Test
    void 한_줄이라도_재고가_부족하면_합계를_구할_때_재고_부족_예외가_발생한다() {
        OrderLines orderLines = new OrderLines(List.of(
                new OrderLine(new Product("코트", 20_000, 10), 2),
                new OrderLine(new Product("모자", 5_000, 1), 3)));

        assertThatThrownBy(orderLines::totalPrice)
                .isExactlyInstanceOf(RuntimeException.class)
                .hasMessage("재고 부족");
    }

    @Test
    void 재고를_차감하면_줄마다_수량만큼_줄어든다() {
        Product coat = new Product("코트", 20_000, 10);
        Product hat = new Product("모자", 5_000, 10);
        OrderLines orderLines = new OrderLines(List.of(new OrderLine(coat, 2), new OrderLine(hat, 3)));

        orderLines.decreaseStock();

        assertThat(coat.getStock()).isEqualTo(8);
        assertThat(hat.getStock()).isEqualTo(7);
    }

    @Test
    void 같은_상품을_두_줄로_나누면_줄마다_재고를_따로_확인해서_재고가_음수가_된다() {
        Product coat = new Product("코트", 20_000, 10);
        OrderLines orderLines = new OrderLines(List.of(new OrderLine(coat, 6), new OrderLine(coat, 6)));

        orderLines.totalPrice();
        orderLines.decreaseStock();

        // 줄마다 10 ≥ 6이라 통과 → 10 − 6 − 6 = −2
        assertThat(coat.getStock()).isEqualTo(-2);
    }
}
