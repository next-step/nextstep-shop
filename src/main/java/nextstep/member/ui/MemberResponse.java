package nextstep.member.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nextstep.member.domain.Member;

@Getter
@AllArgsConstructor
public class MemberResponse {

    private Long id;
    private String name;
    private String grade;

    public MemberResponse(Member member) {
        this(member.getId(), member.getName(), member.getGrade().name());
    }
}
