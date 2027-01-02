package nextstep.point.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PointUsageTest {

    @Test
    void 포인트_1포인트는_1원이다() {
        assertThat(new PointUsage(5_000).toMoney()).isEqualTo(new Money(5_000));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 100, 5_000})
    void 포인트는_100포인트_단위로_사용할_수_있다(int point) {
        assertThat(new PointUsage(point).point()).isEqualTo(new Point(point));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 150, 5_050})
    void 포인트를_100포인트_단위로_사용하지_않으면_실패한다(int point) {
        assertThatThrownBy(() -> new PointUsage(point))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("포인트는 100포인트 단위로 사용할 수 있습니다.");
    }

    @Test
    void 포인트를_0포인트보다_적게_사용하면_실패한다() {
        assertThatThrownBy(() -> new PointUsage(-100))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("포인트는 0포인트 이상 사용할 수 있습니다.");
    }
}
