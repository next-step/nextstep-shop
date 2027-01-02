package nextstep.product.application;

import nextstep.common.domain.Money;
import nextstep.fake.FakeProductRepository;
import nextstep.product.domain.Product;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductServiceTest {

    private final FakeProductRepository productRepository = new FakeProductRepository();
    private final ProductService productService = new ProductService(productRepository);

    private Product 상품(Product product) {
        return productRepository.save(product);
    }

    @Test
    void 상품_가격을_알려준다() {
        Product product = 상품(aProduct().price(20_000).build());

        assertThat(productService.priceOf(product.getId())).isEqualTo(new Money(20_000));
    }

    @Nested
    class 재고_확인 {

        @Test
        void 모든_상품의_재고가_충분하면_통과한다() {
            Product shirt = 상품(aProduct().stock(2).build());
            Product socks = 상품(aProduct().stock(5).build());

            assertThatCode(() -> productService.checkStock(List.of(
                    new ProductQuantity(shirt.getId(), 2),
                    new ProductQuantity(socks.getId(), 1))))
                    .doesNotThrowAnyException();
        }

        @Test
        void 재고가_모자란_상품이_하나라도_있으면_거절한다() {
            Product shirt = 상품(aProduct().stock(5).build());
            Product socks = 상품(aProduct().stock(1).build());

            assertThatThrownBy(() -> productService.checkStock(List.of(
                    new ProductQuantity(shirt.getId(), 1),
                    new ProductQuantity(socks.getId(), 2))))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("재고 부족");
        }
    }

    @Test
    void 상품마다_재고를_수량만큼_줄인다() {
        Product shirt = 상품(aProduct().stock(10).build());
        Product socks = 상품(aProduct().stock(10).build());

        productService.decreaseStock(List.of(
                new ProductQuantity(shirt.getId(), 3),
                new ProductQuantity(socks.getId(), 1)));

        assertThat(shirt.getStock()).isEqualTo(7);
        assertThat(socks.getStock()).isEqualTo(9);
    }
}
