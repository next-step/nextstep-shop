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
    void 가입한_회원의_보유_포인트는_0이다() {
        Member member = Member.join("철수");

        assertThat(member.getPoint()).isZero();
    }

    @Test
    void 등급을_바꾸면_바꾼_등급이_된다() {
        Member member = Member.join("철수");

        member.changeGrade(Grade.VIP);

        assertThat(member.getGrade()).isEqualTo(Grade.VIP);
    }

    @Test
    void 적립할_포인트는_등급별_적립률로_계산하고_보유_포인트는_바꾸지_않는다() {
        Member member = aMember().grade(Grade.GOLD).build();

        // 57,000 × 2% = 1,140
        assertThat(member.earnedPointOf(57_000)).isEqualTo(new Point(1_140));
        assertThat(member.getPoint()).isZero();
    }

    @Test
    void 포인트를_적립하면_보유_포인트에_더한다() {
        Member member = Member.join("철수");

        member.earnPoint(new Point(300));
        member.earnPoint(new Point(100));

        assertThat(member.getPoint()).isEqualTo(400);
    }

    @Test
    void 포인트를_사용하면_보유_포인트에서_뺀다() {
        Member member = Member.join("철수");
        member.earnPoint(new Point(3_000));

        member.usePoint(new Point(1_000));

        assertThat(member.getPoint()).isEqualTo(2_000);
    }

    @Test
    void 포인트_사용이_거절되면_보유_포인트는_그대로다() {
        Member member = aMember().point(2_000).build();

        assertThatThrownBy(() -> member.usePoint(new Point(2_100)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("보유 포인트가 부족합니다.");
        assertThat(member.getPoint()).isEqualTo(2_000);
    }
}
