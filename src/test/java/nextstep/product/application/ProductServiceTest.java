package nextstep.product.application;

import nextstep.common.domain.Money;
import nextstep.common.domain.BusinessRuleException;
import nextstep.fake.FakeProductRepository;
import nextstep.product.domain.Product;
import nextstep.product.domain.ProductQuantities;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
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

        ProductQuantities products = productService.findQuantities(List.of(keyboard.getId(), mouse.getId()), List.of(2, 1));

        assertThat(products.totalPrice()).isEqualTo(new Money(75_000));
    }

    @Test
    void 재고를_수량만큼_차감한다() {
        Product keyboard = productRepository.save(new Product("키보드", 30_000, 10));
        ProductQuantities products = productService.findQuantities(List.of(keyboard.getId()), List.of(3));

        productService.decreaseStocks(products);

        assertThat(keyboard.getStock()).isEqualTo(7);
    }

    @Test
    void 상품_개수와_수량_개수가_다르면_거절한다() {
        Product keyboard = productRepository.save(new Product("키보드", 30_000, 10));

        assertThatThrownBy(() -> productService.findQuantities(List.of(keyboard.getId()), List.of()))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품과 수량의 개수가 같아야 합니다.");
    }

    @Test
    void 상품_목록이_없거나_비어_있으면_거절한다() {
        assertThatThrownBy(() -> productService.findQuantities(null, List.of(1)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("주문할 상품이 없습니다.");
        assertThatThrownBy(() -> productService.findQuantities(List.of(), List.of()))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("주문할 상품이 없습니다.");
    }

    @Test
    void 수량_목록이_없으면_거절한다() {
        assertThatThrownBy(() -> productService.findQuantities(List.of(1L), null))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품과 수량의 개수가 같아야 합니다.");
    }

    @Test
    void 상품_ID나_수량에_빈_값이_있으면_거절한다() {
        Product keyboard = productRepository.save(new Product("키보드", 30_000, 10));

        assertThatThrownBy(() -> productService.findQuantities(Arrays.asList(keyboard.getId(), null), List.of(1, 1)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 ID와 수량은 비어 있을 수 없습니다.");
        assertThatThrownBy(() -> productService.findQuantities(List.of(keyboard.getId()), Arrays.asList((Integer) null)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 ID와 수량은 비어 있을 수 없습니다.");
    }

    @Test
    void 없는_상품이면_거절한다() {
        assertThatThrownBy(() -> productService.findQuantities(List.of(9_999L), List.of(1)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("존재하지 않는 상품입니다: 9999");
    }

    @Test
    void 수량이_1개_미만이면_거절한다() {
        Product keyboard = productRepository.save(new Product("키보드", 30_000, 10));

        assertThatThrownBy(() -> productService.findQuantities(List.of(keyboard.getId()), List.of(0)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("수량은 1개 이상이어야 합니다.");
    }

    @Test
    void 같은_상품을_두_번_담으면_거절한다() {
        Product keyboard = productRepository.save(new Product("키보드", 30_000, 10));

        assertThatThrownBy(() -> productService.findQuantities(
                List.of(keyboard.getId(), keyboard.getId()), List.of(1, 1)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("같은 상품을 여러 줄로 주문할 수 없습니다.");
    }
}
