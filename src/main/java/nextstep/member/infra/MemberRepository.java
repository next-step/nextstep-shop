package nextstep.member.infra;

import nextstep.member.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import javax.persistence.LockModeType;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    /** 회원 행을 비관적 쓰기 락으로 잠가서 읽는다. 트랜잭션 안에서만 쓴다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Member> findWithLockById(Long id);
}
