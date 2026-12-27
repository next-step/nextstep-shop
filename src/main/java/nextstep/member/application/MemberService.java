package nextstep.member.application;

import lombok.RequiredArgsConstructor;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.domain.Point;
import nextstep.member.domain.PointUsage;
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

    /** 회원 행을 쓰기 락으로 잠가서 읽는다. 락은 주문 트랜잭션이 끝날 때까지 유지된다. */
    @Transactional
    public Member findWithLock(Long id) {
        return memberRepository.findWithLockById(id).orElseThrow();
    }

    public Point findPoint(Long id) {
        return find(id).point();
    }

    /** 주문에서 사용한 포인트를 빼고 적립 포인트를 더한다. */
    @Transactional
    public void settlePoints(Member member, PointUsage usage, Point earned) {
        member.usePoint(usage);
        member.earnPoint(earned);
    }
}
