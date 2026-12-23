package nextstep.member.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.Embedded;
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

    @Embedded
    private Point point;

    public Member(String name, Grade grade, String cardNo, String email) {
        this.name = name;
        this.grade = grade;
        this.cardNo = cardNo;
        this.email = email;
        this.point = Point.ZERO;
    }

    public static Member join(String name) {
        return new Member(name, Grade.NORMAL, null, null);
    }

    public void changeGrade(Grade grade) {
        this.grade = grade;
    }

    /** 적립 대상 금액으로 받을 포인트를 계산만 한다. 적립은 earnPoint로 한다. */
    public Point earnedPointOf(int earningAmount) {
        return grade.earnedPoint(earningAmount);
    }

    public void usePoint(Point usedPoint) {
        this.point = point.use(usedPoint);
    }

    public void earnPoint(Point earnedPoint) {
        this.point = point.plus(earnedPoint);
    }

    /** 응답 출력용 보유 포인트. */
    public int getPoint() {
        return point.value();
    }
}
