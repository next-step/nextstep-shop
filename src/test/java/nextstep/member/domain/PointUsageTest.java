package nextstep.member.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PointUsageTest {

    @ParameterizedTest
    @ValueSource(ints = {0, 100, 5_000})
    void 포인트는_100포인트_단위로_사용할_수_있다(int value) {
        assertThat(new PointUsage(value).point()).isEqualTo(new Point(value));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 150, 99, 5_050})
    void 포인트가_100포인트_단위가_아니면_거절한다(int value) {
        assertThatThrownBy(() -> new PointUsage(value))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("포인트는 100포인트 단위로 사용할 수 있습니다.");
    }

    @Test
    void 사용할_포인트가_음수이면_거절한다() {
        assertThatThrownBy(() -> new PointUsage(-100))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("사용할 포인트는 0 이상이어야 합니다.");
    }

    @Test
    void 포인트를_쓰지_않으면_0포인트다() {
        assertThat(PointUsage.NONE.point()).isEqualTo(Point.ZERO);
    }
}
