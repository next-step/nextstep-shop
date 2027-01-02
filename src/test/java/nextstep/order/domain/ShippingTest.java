package nextstep.order.domain;

import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShippingTest {

    @Test
    void 무료_배송의_배송비는_0원이다() {
        assertThat(Shipping.FREE.fee()).isEqualTo(Money.ZERO);
    }

    @Test
    void 배송비를_붙이면_배송비는_3000원이다() {
        assertThat(Shipping.CHARGED.fee()).isEqualTo(new Money(3_000));
    }

    @Test
    void 아직_정하지_않은_배송은_면제하면_무료_배송이_된다() {
        assertThat(Shipping.UNDECIDED.exempt()).isEqualTo(Shipping.FREE);
    }

    @Test
    void 무료_배송은_다시_면제해도_무료_배송이다() {
        assertThat(Shipping.FREE.exempt()).isEqualTo(Shipping.FREE);
    }

    @Test
    void 배송비를_붙인_뒤에는_면제할_수_없다() {
        assertThatThrownBy(Shipping.CHARGED::exempt)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("배송비를 붙인 뒤에는 무료 배송으로 바꿀 수 없습니다.");
    }

    @Test
    void 아직_정하지_않은_배송만_미정이다() {
        assertThat(Shipping.UNDECIDED.isUndecided()).isTrue();
        assertThat(Shipping.FREE.isUndecided()).isFalse();
        assertThat(Shipping.CHARGED.isUndecided()).isFalse();
    }
}
