package nextstep.point.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PointTest {

    @Test
    void 포인트는_0보다_작을_수_없다() {
        assertThatThrownBy(() -> new Point(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("포인트는 0보다 작을 수 없습니다: -1");
    }

    @Test
    void 포인트를_더한다() {
        assertThat(new Point(1_000).plus(new Point(300))).isEqualTo(new Point(1_300));
    }

    @Test
    void 포인트를_뺀다() {
        assertThat(new Point(1_000).minus(new Point(300))).isEqualTo(new Point(700));
    }

    @Test
    void 빼는_포인트가_더_크면_0보다_작아지므로_뺄_수_없다() {
        assertThatThrownBy(() -> new Point(100).minus(new Point(300)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 다른_포인트보다_적은지_비교한다() {
        assertThat(new Point(299).isLessThan(new Point(300))).isTrue();
        assertThat(new Point(300).isLessThan(new Point(300))).isFalse();
    }
}
