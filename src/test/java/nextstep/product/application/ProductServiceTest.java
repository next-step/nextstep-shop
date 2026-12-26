package nextstep.product.application;

import nextstep.common.domain.Money;
import nextstep.common.domain.BusinessRuleException;
import nextstep.fake.FakeProductRepository;
import nextstep.product.domain.Product;
import nextstep.product.domain.ProductIdQuantities;
import nextstep.product.domain.ProductQuantities;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductServiceTest {

    private final FakeProductRepository productRepository = new FakeProductRepository();
    private final ProductService productService = new ProductService(productRepository);

    @Test
    void 상품_ID와_수량을_같은_순서로_묶는다() {
        Product keyboard = productRepository.save(new Product("키보드", 30_000, 10));
        Product mouse = productRepository.save(new Product("마우스", 15_000, 5));

        ProductQuantities products = productService.findQuantities(new ProductIdQuantities(List.of(keyboard.getId(), mouse.getId()), List.of(2, 1)));

        assertThat(products.totalPrice()).isEqualTo(new Money(75_000));
    }

    @Test
    void 재고를_수량만큼_차감한다() {
        Product keyboard = productRepository.save(new Product("키보드", 30_000, 10));
        ProductQuantities products = productService.findQuantities(new ProductIdQuantities(List.of(keyboard.getId()), List.of(3)));

        productService.decreaseStocks(products);

        assertThat(keyboard.getStock()).isEqualTo(7);
    }

    @Test
    void 없는_상품이면_거절한다() {
        assertThatThrownBy(() -> productService.findQuantities(new ProductIdQuantities(List.of(9_999L), List.of(1))))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("존재하지 않는 상품입니다: 9999");
    }
}
