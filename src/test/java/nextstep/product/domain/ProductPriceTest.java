package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductPriceTest {

    @Test
    void 가격은_0원이어도_된다() {
        assertThatCode(() -> new ProductPrice(0)).doesNotThrowAnyException();
    }

    @Test
    void 가격이_음수이면_거절한다() {
        assertThatThrownBy(() -> new ProductPrice(-1))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("상품 가격은 0원 이상이어야 합니다.");
    }

    @Test
    void 금액은_단가에_수량을_곱한_값이다() {
        assertThat(new ProductPrice(10_000).totalFor(new Quantity(3))).isEqualTo(new Money(30_000));
    }

    @Test
    void 무료_상품의_금액은_수량과_상관없이_0원이다() {
        assertThat(new ProductPrice(0).totalFor(new Quantity(5))).isEqualTo(Money.ZERO);
    }

    @Test
    void 금액이_int_범위를_넘으면_ArithmeticException이_난다() {
        assertThatThrownBy(() -> new ProductPrice(1_000_000_000).totalFor(new Quantity(3)))
                .isExactlyInstanceOf(ArithmeticException.class);
    }
}
