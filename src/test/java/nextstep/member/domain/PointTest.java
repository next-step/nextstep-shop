package nextstep.member.domain;

import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PointTest {

    @Test
    void 포인트는_0보다_작을_수_없다() {
        assertThatThrownBy(() -> new Point(-1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 포인트를_더한다() {
        assertThat(new Point(5_000).plus(new Point(1_040))).isEqualTo(new Point(6_040));
    }

    @Test
    void 포인트를_뺀다() {
        assertThat(new Point(10_000).minus(new Point(5_000))).isEqualTo(new Point(5_000));
    }

    @Test
    void 가진_포인트보다_많이_빼면_예외가_난다() {
        assertThatThrownBy(() -> new Point(100).minus(new Point(200))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 더한_포인트가_넘치면_예외가_난다() {
        assertThatThrownBy(() -> new Point(Integer.MAX_VALUE).plus(new Point(1))).isInstanceOf(ArithmeticException.class);
    }

    @Test
    void 포인트_1은_1원이다() {
        assertThat(new Point(3_000).toMoney()).isEqualTo(new Money(3_000));
    }
}
