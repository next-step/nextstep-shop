package nextstep.point.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;
import nextstep.point.domain.EarningRate;
import nextstep.point.domain.MemberPoint;
import nextstep.point.domain.Point;
import nextstep.point.domain.PointUsage;
import nextstep.point.infra.MemberPointRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PointService {

    private final MemberPointRepository memberPointRepository;

    /** 회원의 보유 포인트. 한 번도 적립하지 않은 회원은 0포인트다. */
    public Point find(Long memberId) {
        return memberPointRepository.findByMemberId(memberId)
                .map(MemberPoint::getPoint)
                .orElse(Point.ZERO);
    }

    /** 주문에 포인트를 사용한다. 보유 포인트보다 많이 사용할 수 없다. 한 번도 적립하지 않은 회원은 0포인트로 본다. */
    @Transactional
    public void use(Long memberId, PointUsage usage) {
        MemberPoint memberPoint = memberPointOf(memberId);
        memberPoint.use(usage);
        memberPointRepository.save(memberPoint);
    }

    /** 적립 대상 금액에 등급별 적립률을 곱한 적립 포인트. 1포인트 미만은 버린다. */
    public Point earnablePoint(Grade grade, Money earnableAmount) {
        return new EarningRate(grade).earn(earnableAmount);
    }

    /** 보유 포인트에 적립 포인트를 더한다. 한 번도 적립하지 않은 회원은 0포인트에서 시작한다. */
    @Transactional
    public void earn(Long memberId, Point earned) {
        MemberPoint memberPoint = memberPointOf(memberId);
        memberPoint.earn(earned);
        memberPointRepository.save(memberPoint);
    }

    private MemberPoint memberPointOf(Long memberId) {
        return memberPointRepository.findByMemberId(memberId)
                .orElseGet(() -> new MemberPoint(memberId));
    }
}
