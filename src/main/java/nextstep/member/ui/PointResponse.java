package nextstep.member.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nextstep.member.domain.Member;

@Getter
@AllArgsConstructor
public class PointResponse {

    private int point;

    public PointResponse(Member member) {
        this(member.getPoint());
    }
}
