package nextstep.point.application;

import lombok.RequiredArgsConstructor;
import nextstep.point.domain.MemberPoint;
import nextstep.point.domain.Point;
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
}
