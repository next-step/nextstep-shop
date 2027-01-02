package nextstep.member.application;

import lombok.RequiredArgsConstructor;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    @Transactional
    public Long join(String name) {
        return memberRepository.save(Member.join(name)).getId();
    }

    @Transactional
    public void changeGrade(Long id, Grade grade) {
        find(id).changeGrade(grade);
    }

    public Member find(Long id) {
        return memberRepository.findById(id).orElseThrow();
    }

    /** 주문에 필요한 주문자 정보. 없는 회원이면 NoSuchElementException이 난다. */
    public Orderer orderer(Long memberId) {
        Member member = find(memberId);
        return new Orderer(member.getGrade(), member.getCardNo(), member.getEmail());
    }
}
