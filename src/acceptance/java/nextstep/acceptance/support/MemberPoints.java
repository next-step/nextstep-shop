package nextstep.acceptance.support;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import static org.assertj.core.api.Assertions.assertThat;

/** 포인트 지급 API가 없어서 인수 테스트의 Given에서 보유 포인트를 DB에 직접 저장한다. */
@Component
public class MemberPoints {

    private final JdbcTemplate jdbcTemplate;

    public MemberPoints(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void 보유_포인트를_저장한다(Long 회원_id, int 보유_포인트) {
        int updated = jdbcTemplate.update("UPDATE member SET point = ? WHERE id = ?", 보유_포인트, 회원_id);
        assertThat(updated).as("보유 포인트를 저장한 회원 수").isEqualTo(1);
    }
}
