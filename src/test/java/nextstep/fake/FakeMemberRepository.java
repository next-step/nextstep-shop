package nextstep.fake;

import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;

import java.util.Optional;

public class FakeMemberRepository extends FakeJpaRepository<Member> implements MemberRepository {

    /** 메모리 저장소라 잠글 것이 없다. */
    @Override
    public Optional<Member> findWithLockById(Long id) {
        return findById(id);
    }
}
