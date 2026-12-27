package nextstep.member.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static nextstep.fixture.MemberBuilder.aMember;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberTest {

    @Test
    void 가입한_회원의_이름은_입력한_이름이다() {
        Member member = Member.join("철수");

        assertThat(member.getName()).isEqualTo("철수");
    }

    @Test
    void 가입한_회원의_등급은_일반이다() {
        Member member = Member.join("철수");

        assertThat(member.getGrade()).isEqualTo(Grade.NORMAL);
    }

    @Test
    void 등급을_바꾸면_바꾼_등급이_된다() {
        Member member = Member.join("철수");

        member.changeGrade(Grade.VIP);

        assertThat(member.getGrade()).isEqualTo(Grade.VIP);
    }

    @Test
    void 가입한_회원의_보유_포인트는_0이다() {
        assertThat(Member.join("철수").point()).isEqualTo(Point.ZERO);
    }

    @Test
    void 포인트를_사용하면_보유_포인트가_줄어든다() {
        Member member = aMember().point(10_000).build();

        member.usePoint(new PointUsage(5_000));

        assertThat(member.point()).isEqualTo(new Point(5_000));
    }

    @Test
    void 보유_포인트를_모두_사용할_수_있다() {
        Member member = aMember().point(3_000).build();

        member.usePoint(new PointUsage(3_000));

        assertThat(member.point()).isEqualTo(Point.ZERO);
    }

    @Test
    void 보유_포인트보다_많이_사용하면_거절하고_보유_포인트는_그대로다() {
        Member member = aMember().point(2_000).build();

        assertThatThrownBy(() -> member.usePoint(new PointUsage(3_000)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("보유 포인트보다 많이 사용할 수 없습니다.");
        assertThat(member.point()).isEqualTo(new Point(2_000));
    }

    @Test
    void 사용_가능한지_확인만_하면_보유_포인트는_그대로다() {
        Member member = aMember().point(2_000).build();

        member.checkUsable(new PointUsage(2_000));

        assertThat(member.point()).isEqualTo(new Point(2_000));
    }

    @Test
    void 포인트를_적립하면_보유_포인트가_늘어난다() {
        Member member = aMember().point(5_000).build();

        member.earnPoint(new Point(1_040));

        assertThat(member.point()).isEqualTo(new Point(6_040));
    }
}
