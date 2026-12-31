package nextstep.member.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.NotFoundException;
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
        checkId(id);
        return memberRepository.findById(id).orElseThrow(() -> notFoundException(id));
    }

    /** 회원 행을 쓰기 락으로 잠가서 읽는다. 락은 주문 트랜잭션이 끝날 때까지 유지된다. */
    @Transactional
    public Member findWithLock(Long id) {
        checkId(id);
        return memberRepository.findWithLockById(id).orElseThrow(() -> notFoundException(id));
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

    private static void checkId(Long id) {
        if (id == null) {
            throw new BusinessRuleException("회원 ID가 필요합니다.");
        }
    }

    private static NotFoundException notFoundException(Long id) {
        return new NotFoundException("존재하지 않는 회원입니다: " + id);
    }
}
