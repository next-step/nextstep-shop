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

    private static final int POINT_UNIT = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Grade grade;

    private String cardNo;

    private String email;

    private int point;

    public Member(String name, Grade grade, String cardNo, String email) {
        this.name = name;
        this.grade = grade;
        this.cardNo = cardNo;
        this.email = email;
    }

    public static Member join(String name) {
        return new Member(name, Grade.NORMAL, null, null);
    }

    public void changeGrade(Grade grade) {
        this.grade = grade;
    }

    /** 적립 대상 금액으로 받을 포인트를 계산만 한다. 적립은 earnPoint로 한다. */
    public int earnedPointOf(int earningAmount) {
        return grade.earnedPoint(earningAmount);
    }

    public void usePoint(int usedPoint) {
        validateUsablePoint(usedPoint);
        this.point -= usedPoint;
    }

    private void validateUsablePoint(int usedPoint) {
        if (usedPoint < 0) {
            throw new BusinessRuleException("사용 포인트는 0 이상이어야 합니다.");
        }
        if (usedPoint % POINT_UNIT != 0) {
            throw new BusinessRuleException("포인트는 100포인트 단위로 사용할 수 있습니다.");
        }
        if (usedPoint > point) {
            throw new BusinessRuleException("보유 포인트가 부족합니다.");
        }
    }

    public void earnPoint(int earnedPoint) {
        this.point += earnedPoint;
    }
}
