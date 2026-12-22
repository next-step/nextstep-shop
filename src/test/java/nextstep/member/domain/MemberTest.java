package nextstep.member.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
    void 보유_포인트를_모두_사용할_수_있다() {
        Member member = aMember().point(2_000).build();

        member.usePoint(new Point(2_000));

        assertThat(member.getPoint()).isZero();
    }

    @ParameterizedTest(name = "{0}포인트 → {1}")
    @CsvSource({
            "2100, 보유 포인트가 부족합니다.",
            "150, 포인트는 100포인트 단위로 사용할 수 있습니다.",
            "-100, 사용 포인트는 0 이상이어야 합니다."
    })
    void 사용_조건을_어기면_거절하고_보유_포인트는_그대로다(int usePoint, String message) {
        Member member = aMember().point(2_000).build();

        assertThatThrownBy(() -> member.usePoint(new Point(usePoint)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage(message);
        assertThat(member.getPoint()).isEqualTo(2_000);
    }
}
