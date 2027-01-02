package nextstep.member.application;

import nextstep.fake.FakeMemberRepository;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberServiceTest {

    private final FakeMemberRepository memberRepository = new FakeMemberRepository();
    private final MemberService memberService = new MemberService(memberRepository);

    @Test
    void 주문자_정보는_회원의_등급_카드_번호_이메일이다() {
        Member member = memberRepository.save(new Member("홍길동", Grade.GOLD, "1234-5678", "hong@example.com"));

        assertThat(memberService.orderer(member.getId()))
                .isEqualTo(new Orderer(Grade.GOLD, "1234-5678", "hong@example.com"));
    }

    @Test
    void 없는_회원이면_주문자_정보를_줄_수_없다() {
        assertThatThrownBy(() -> memberService.orderer(99L))
                .isInstanceOf(NoSuchElementException.class);
    }
}
