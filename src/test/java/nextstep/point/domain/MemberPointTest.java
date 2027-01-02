package nextstep.point.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberPointTest {

    private static final Long MEMBER_ID = 1L;

    @Test
    void 처음에는_보유_포인트가_0이다() {
        assertThat(new MemberPoint(MEMBER_ID).getPoint()).isEqualTo(Point.ZERO);
    }

    @Test
    void 적립하면_보유_포인트가_늘어난다() {
        MemberPoint memberPoint = new MemberPoint(MEMBER_ID, new Point(1_000));

        memberPoint.earn(new Point(300));

        assertThat(memberPoint.getPoint()).isEqualTo(new Point(1_300));
    }

    @Test
    void 사용하면_보유_포인트가_줄어든다() {
        MemberPoint memberPoint = new MemberPoint(MEMBER_ID, new Point(10_000));

        memberPoint.use(new PointUsage(5_000));

        assertThat(memberPoint.getPoint()).isEqualTo(new Point(5_000));
    }

    @Test
    void 보유_포인트를_모두_사용할_수_있다() {
        MemberPoint memberPoint = new MemberPoint(MEMBER_ID, new Point(3_000));

        memberPoint.use(new PointUsage(3_000));

        assertThat(memberPoint.getPoint()).isEqualTo(Point.ZERO);
    }

    @Test
    void 보유_포인트보다_많이_사용하면_실패하고_보유_포인트는_그대로다() {
        MemberPoint memberPoint = new MemberPoint(MEMBER_ID, new Point(2_000));

        assertThatThrownBy(() -> memberPoint.use(new PointUsage(3_000)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("보유 포인트보다 많이 사용할 수 없습니다.");
        assertThat(memberPoint.getPoint()).isEqualTo(new Point(2_000));
    }
}
