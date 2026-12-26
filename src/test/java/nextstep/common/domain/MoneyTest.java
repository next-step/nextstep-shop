package nextstep.common.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void 음수_금액은_만들_수_없다() {
        assertThatThrownBy(() -> new Money(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("금액은 0원 이상이어야 합니다: -1");
    }

    @Test
    void 금액은_0원이어도_만들_수_있다() {
        assertThat(new Money(0)).isEqualTo(Money.ZERO);
    }

    @Test
    void 더한다() {
        assertThat(new Money(1_000).plus(new Money(2_500))).isEqualTo(new Money(3_500));
    }

    @Test
    void 더한_금액이_int_범위를_넘으면_예외가_난다() {
        assertThatThrownBy(() -> new Money(Integer.MAX_VALUE).plus(new Money(1)))
                .isInstanceOf(ArithmeticException.class);
    }

    @Test
    void 뺀다() {
        assertThat(new Money(3_000).minus(new Money(1_000))).isEqualTo(new Money(2_000));
    }

    @Test
    void 뺄_금액이_더_크면_예외가_난다() {
        assertThatThrownBy(() -> new Money(1_000).minus(new Money(1_001)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 곱한다() {
        assertThat(new Money(10_000).times(3)).isEqualTo(new Money(30_000));
    }

    @Test
    void 곱한_금액이_int_범위를_넘으면_예외가_난다() {
        assertThatThrownBy(() -> new Money(2_000_000_000).times(2))
                .isInstanceOf(ArithmeticException.class);
    }

    @Test
    void 작은_금액을_고른다() {
        assertThat(new Money(1_000).min(new Money(2_000))).isEqualTo(new Money(1_000));
        assertThat(new Money(2_000).min(new Money(1_000))).isEqualTo(new Money(1_000));
    }

    @Test
    void 금액을_비교한다() {
        assertThat(new Money(999).isLessThan(new Money(1_000))).isTrue();
        assertThat(new Money(1_000).isLessThan(new Money(1_000))).isFalse();
        assertThat(new Money(1_000).isAtLeast(new Money(1_000))).isTrue();
        assertThat(new Money(999).isAtLeast(new Money(1_000))).isFalse();
    }
}
