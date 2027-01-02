package nextstep.fake;

import nextstep.point.domain.MemberPoint;
import nextstep.point.infra.MemberPointRepository;

import java.util.Optional;

public class FakeMemberPointRepository extends FakeJpaRepository<MemberPoint> implements MemberPointRepository {

    @Override
    public Optional<MemberPoint> findByMemberId(Long memberId) {
        return findAllBy(memberPoint -> memberPoint.getMemberId().equals(memberId)).stream().findFirst();
    }
}
