package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductIdQuantitiesTest {

    @Test
    void 상품_목록이_없거나_비어_있으면_만들_수_없다() {
        assertThatThrownBy(() -> new ProductIdQuantities(null, List.of(1)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("주문할 상품이 없습니다.");
        assertThatThrownBy(() -> new ProductIdQuantities(List.of(), List.of()))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("주문할 상품이 없습니다.");
    }

    @Test
    void 상품과_수량의_개수가_다르면_만들_수_없다() {
        assertThatThrownBy(() -> new ProductIdQuantities(List.of(1L), List.of()))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품과 수량의 개수가 같아야 합니다.");
        assertThatThrownBy(() -> new ProductIdQuantities(List.of(1L), null))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품과 수량의 개수가 같아야 합니다.");
    }

    @Test
    void 상품_ID나_수량에_빈_값이_있으면_만들_수_없다() {
        assertThatThrownBy(() -> new ProductIdQuantities(Arrays.asList(1L, null), List.of(1, 1)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 ID와 수량은 비어 있을 수 없습니다.");
        assertThatThrownBy(() -> new ProductIdQuantities(List.of(1L), Arrays.asList((Integer) null)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 ID와 수량은 비어 있을 수 없습니다.");
    }

    @Test
    void 수량이_1개_미만이면_만들_수_없다() {
        assertThatThrownBy(() -> new ProductIdQuantities(List.of(1L), List.of(0)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("수량은 1개 이상이어야 합니다.");
    }

    @Test
    void 같은_상품_ID가_두_번_나오면_만들_수_없다() {
        assertThatThrownBy(() -> new ProductIdQuantities(List.of(1L, 1L), List.of(1, 1)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("같은 상품을 여러 줄로 주문할 수 없습니다.");
    }

    @Test
    void 상품을_ID가_작은_것부터_잠근다() {
        ProductIdQuantities request = new ProductIdQuantities(List.of(3L, 1L, 2L), List.of(1, 1, 1));

        assertThat(request.lockOrder()).containsExactly(1L, 2L, 3L);
    }

    @Test
    void 읽어_온_상품과_수량을_입력_순서대로_짝짓는다() {
        Product keyboard = 상품(1L, "키보드", 30_000);
        Product mouse = 상품(2L, "마우스", 15_000);
        ProductIdQuantities request = new ProductIdQuantities(List.of(2L, 1L), List.of(1, 2));

        ProductQuantities result = request.toProductQuantities(new Products(List.of(keyboard, mouse)));

        assertThat(result.totalPrice()).isEqualTo(new Money(75_000));
    }

    @Test
    void 없는_상품이_있으면_짝지을_수_없다() {
        ProductIdQuantities request = new ProductIdQuantities(List.of(1L, 9_999L), List.of(1, 1));
        Products products = new Products(List.of(상품(1L, "키보드", 30_000)));

        assertThatThrownBy(() -> request.toProductQuantities(products))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("존재하지 않는 상품입니다: 9999");
    }

    private Product 상품(Long id, String name, int price) {
        Product product = new Product(name, price, 10);
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }
}
