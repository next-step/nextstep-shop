package nextstep.member.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PointTest {

    @Test
    void 값이_같으면_같은_포인트다() {
        assertThat(new Point(1_000)).isEqualTo(new Point(1_000));
        assertThat(new Point(0)).isEqualTo(Point.ZERO);
    }

    @Test
    void 포인트는_0보다_작을_수_없다() {
        assertThatThrownBy(() -> new Point(-1))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("사용 포인트는 0 이상이어야 합니다.");
    }

    @Test
    void 더하면_합친_포인트를_새로_만들고_원래_포인트는_그대로다() {
        Point point = new Point(300);

        assertThat(point.plus(new Point(1_140))).isEqualTo(new Point(1_440));
        assertThat(point).isEqualTo(new Point(300));
    }

    @ParameterizedTest(name = "보유 {0}, 사용 {1} → {2}")
    @CsvSource({
            "3000, 1000, 2000",
            "2000, 2000, 0",    // 모두 사용
            "1140, 1100, 40",   // 보유 포인트는 100포인트 단위가 아니어도 된다
            "2000, 0, 2000"     // 사용하지 않음
    })
    void 사용하면_남은_포인트를_새로_만든다(int point, int usedPoint, int expected) {
        assertThat(new Point(point).use(new Point(usedPoint))).isEqualTo(new Point(expected));
    }

    @Test
    void 포인트는_100포인트_단위로만_사용할_수_있다() {
        assertThatThrownBy(() -> new Point(2_000).use(new Point(150)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("포인트는 100포인트 단위로 사용할 수 있습니다.");
    }

    @Test
    void 보유_포인트보다_많이_사용할_수_없다() {
        assertThatThrownBy(() -> new Point(2_000).use(new Point(2_100)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("보유 포인트가 부족합니다.");
    }

    @Test
    void _1포인트는_1원이다() {
        assertThat(new Point(5_000).toWon()).isEqualTo(5_000);
    }
}
