package nextstep.member.domain;


import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.common.domain.BusinessRuleException;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Grade grade;

    private String cardNo;

    private String email;

    /** 보유 포인트. 바깥에는 Point로만 내보낸다. */
    @Getter(AccessLevel.NONE)
    private int point;

    public Member(String name, Grade grade, String cardNo, String email) {
        this(name, grade, cardNo, email, Point.ZERO);
    }

    public Member(String name, Grade grade, String cardNo, String email, Point point) {
        this.name = name;
        this.grade = grade;
        this.cardNo = cardNo;
        this.email = email;
        this.point = point.value();
    }

    public static Member join(String name) {
        return new Member(name, Grade.NORMAL, null, null);
    }

    public void changeGrade(Grade grade) {
        this.grade = grade;
    }

    public Point point() {
        return new Point(point);
    }

    /** 보유 포인트보다 많이 사용하려 하면 BusinessRuleException을 던진다. 상태는 바꾸지 않는다. */
    public void checkUsable(PointUsage usage) {
        if (point().isLessThan(usage.point())) {
            throw new BusinessRuleException("보유 포인트보다 많이 사용할 수 없습니다.");
        }
    }

    public void usePoint(PointUsage usage) {
        checkUsable(usage);
        this.point = point().minus(usage.point()).value();
    }

    public void earnPoint(Point earned) {
        this.point = point().plus(earned).value();
    }
}
