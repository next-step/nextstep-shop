package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;

import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Test
    void 이름이_없거나_비어_있으면_만들_수_없다() {
        assertThatThrownBy(() -> new Product(null, 10_000, 1))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 이름은 비어 있을 수 없습니다.");
        assertThatThrownBy(() -> new Product(" ", 10_000, 1))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 이름은 비어 있을 수 없습니다.");
    }

    @Test
    void 가격이_음수면_만들_수_없다() {
        assertThatThrownBy(() -> new Product("셔츠", -1, 1))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 가격은 0원 이상이어야 합니다.");
    }

    @Test
    void 재고가_음수면_만들_수_없다() {
        assertThatThrownBy(() -> new Product("셔츠", 10_000, -1))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 재고는 0개 이상이어야 합니다.");
    }

    @Test
    void 가격과_재고가_0이어도_만들_수_있다() {
        assertThatCode(() -> new Product("사은품", 0, 0)).doesNotThrowAnyException();
    }

    @Test
    void 값_객체로_만들어도_원시값으로_만든_상품과_같은_값을_갖는다() {
        Product product = new Product(new ProductName("셔츠"), new ProductPrice(10_000), new Stock(3));

        assertThat(product.getName()).isEqualTo("셔츠");
        assertThat(product.getPrice()).isEqualTo(10_000);
        assertThat(product.getStock()).isEqualTo(3);
    }

    @Test
    void 재고가_수량보다_적으면_재고_부족_예외가_난다() {
        Product product = aProduct().stock(1).build();

        assertThatThrownBy(() -> product.checkStock(new Quantity(2)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("재고가 부족합니다.");
    }

    @Test
    void 재고와_수량이_같으면_예외가_나지_않는다() {
        Product product = aProduct().stock(2).build();

        assertThatCode(() -> product.checkStock(new Quantity(2))).doesNotThrowAnyException();
    }

    @Test
    void 금액은_단가에_수량을_곱한_값이다() {
        Product product = aProduct().price(10_000).build();

        assertThat(product.calculatePrice(new Quantity(3))).isEqualTo(new Money(30_000));
    }

    @Test
    void 재고를_차감하면_남은_재고가_줄어든다() {
        Product product = aProduct().stock(5).build();

        product.decreaseStock(new Quantity(3));

        assertThat(product.getStock()).isEqualTo(2);
    }

    @Test
    void 재고보다_많이_차감하면_재고_부족_예외가_나고_재고는_그대로다() {
        Product product = aProduct().stock(5).build();

        product.decreaseStock(new Quantity(3));

        assertThatThrownBy(() -> product.decreaseStock(new Quantity(3)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("재고가 부족합니다.");
        assertThat(product.getStock()).isEqualTo(2);
    }
}
