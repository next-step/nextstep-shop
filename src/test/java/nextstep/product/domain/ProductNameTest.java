package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductNameTest {

    @Test
    void 이름이_있으면_만들_수_있다() {
        assertThatCode(() -> new ProductName("셔츠")).doesNotThrowAnyException();
    }

    @Test
    void 이름이_없으면_거절한다() {
        assertThatThrownBy(() -> new ProductName(null))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 이름은 비어 있을 수 없습니다.");
    }

    @Test
    void 이름이_공백뿐이면_거절한다() {
        assertThatThrownBy(() -> new ProductName(" "))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 이름은 비어 있을 수 없습니다.");
    }
}
