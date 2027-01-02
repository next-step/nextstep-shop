package nextstep.acceptance.support;

import nextstep.point.domain.MemberPoint;
import nextstep.point.domain.Point;
import nextstep.point.infra.MemberPointRepository;
import org.springframework.stereotype.Component;

/** 포인트 지급 API가 없으므로 시나리오의 보유 포인트를 저장소에 직접 저장한다. */
@Component
public class PointFixture {

    private final MemberPointRepository memberPointRepository;

    public PointFixture(MemberPointRepository memberPointRepository) {
        this.memberPointRepository = memberPointRepository;
    }

    public void 보유_포인트를_저장한다(Long 회원_id, int 포인트) {
        memberPointRepository.save(new MemberPoint(회원_id, new Point(포인트)));
    }
}
