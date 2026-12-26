package nextstep.product.domain;

import nextstep.common.domain.Money;
import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductQuantitiesTest {

    @Test
    void 여러_상품의_가격_곱하기_수량을_합산한다() {
        ProductQuantities lines = new ProductQuantities(List.of(
                new ProductQuantity(new Product("키보드", 30_000, 10), 2),
                new ProductQuantity(new Product("마우스", 15_000, 5), 1)
        ));

        assertThat(lines.totalPrice()).isEqualTo(new Money(75_000));
    }

    @Test
    void 모든_상품의_재고가_충분하면_재고_확인을_통과한다() {
        ProductQuantities lines = new ProductQuantities(List.of(
                new ProductQuantity(new Product("키보드", 30_000, 2), 2),
                new ProductQuantity(new Product("마우스", 15_000, 1), 1)
        ));

        assertThatCode(lines::checkStocks).doesNotThrowAnyException();
    }

    @Test
    void 재고가_부족한_상품이_하나만_있어도_예외가_발생한다() {
        ProductQuantities lines = new ProductQuantities(List.of(
                new ProductQuantity(new Product("키보드", 30_000, 10), 1),
                new ProductQuantity(new Product("마우스", 15_000, 1), 2)
        ));

        assertThatThrownBy(lines::checkStocks)
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("재고가 부족합니다.");
    }

    @Test
    void 모든_상품의_재고를_주문_수량만큼_차감한다() {
        Product keyboard = new Product("키보드", 30_000, 10);
        Product mouse = new Product("마우스", 15_000, 5);
        ProductQuantities lines = new ProductQuantities(List.of(
                new ProductQuantity(keyboard, 2),
                new ProductQuantity(mouse, 3)
        ));

        lines.decreaseStocks();

        assertThat(keyboard.getStock()).isEqualTo(8);
        assertThat(mouse.getStock()).isEqualTo(2);
    }

    @Test
    void 같은_상품이_두_줄_이상이면_만들_수_없다() {
        Product keyboard = new Product("키보드", 10_000, 3);

        assertThatThrownBy(() -> new ProductQuantities(List.of(
                new ProductQuantity(keyboard, 2),
                new ProductQuantity(keyboard, 2)
        )))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("같은 상품을 여러 줄로 주문할 수 없습니다.");
    }

    @Test
    void 이름과_가격이_같아도_다른_상품이면_따로_센다() {
        ProductQuantities lines = new ProductQuantities(List.of(
                new ProductQuantity(new Product("키보드", 10_000, 3), 1),
                new ProductQuantity(new Product("키보드", 10_000, 3), 1)
        ));

        assertThat(lines.totalPrice()).isEqualTo(new Money(20_000));
    }
}
