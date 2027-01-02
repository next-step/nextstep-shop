package nextstep.point.application;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import nextstep.fake.FakeMemberPointRepository;
import nextstep.member.domain.Grade;
import nextstep.point.domain.MemberPoint;
import nextstep.point.domain.Point;
import nextstep.point.domain.PointUsage;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PointServiceTest {

    private static final Long MEMBER_ID = 1L;

    private final FakeMemberPointRepository memberPointRepository = new FakeMemberPointRepository();
    private final PointService pointService = new PointService(memberPointRepository);

    private void 보유_포인트(int point) {
        memberPointRepository.save(new MemberPoint(MEMBER_ID, new Point(point)));
    }

    private Point 보유_포인트() {
        return memberPointRepository.findByMemberId(MEMBER_ID).orElseThrow().getPoint();
    }

    @Nested
    class 포인트_사용 {

        @Test
        void 보유_포인트에서_사용한_포인트를_뺀다() {
            보유_포인트(10_000);

            pointService.use(MEMBER_ID, new PointUsage(5_000));

            assertThat(보유_포인트()).isEqualTo(new Point(5_000));
        }

        @Test
        void 포인트가_없던_회원은_0포인트로_보고_사용한다() {
            pointService.use(MEMBER_ID, PointUsage.NONE);

            assertThat(보유_포인트()).isEqualTo(Point.ZERO);
        }

        @Test
        void 보유_포인트보다_많이_사용하면_거절하고_보유_포인트는_그대로다() {
            보유_포인트(2_000);

            assertThatThrownBy(() -> pointService.use(MEMBER_ID, new PointUsage(3_000)))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("보유 포인트보다 많이 사용할 수 없습니다.");
            assertThat(보유_포인트()).isEqualTo(new Point(2_000));
        }

        @Test
        void 포인트가_없던_회원이_포인트를_사용하면_거절한다() {
            assertThatThrownBy(() -> pointService.use(MEMBER_ID, new PointUsage(100)))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("보유 포인트보다 많이 사용할 수 없습니다.");
            assertThat(memberPointRepository.findByMemberId(MEMBER_ID)).isEmpty();
        }
    }

    @Nested
    class 포인트_적립 {

        @Test
        void 보유_포인트에_적립_포인트를_더한다() {
            보유_포인트(1_000);

            pointService.earn(MEMBER_ID, new Point(1_140));

            assertThat(보유_포인트()).isEqualTo(new Point(2_140));
        }

        @Test
        void 포인트가_없던_회원은_적립_포인트만큼_보유한다() {
            pointService.earn(MEMBER_ID, new Point(300));

            assertThat(보유_포인트()).isEqualTo(new Point(300));
        }
    }

    @Test
    void 적립_대상_금액에_등급별_적립률을_곱해_적립_포인트를_정한다() {
        // 52,000 × 2%
        assertThat(pointService.earnablePoint(Grade.GOLD, new Money(52_000))).isEqualTo(new Point(1_040));
    }
}
