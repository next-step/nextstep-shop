package nextstep.member.domain;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import nextstep.common.domain.BusinessRuleException;

import javax.persistence.Column;
import javax.persistence.Embeddable;

/** 포인트. 0보다 작을 수 없고, 더하거나 쓰면 새 포인트를 만든다. */
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Point {

    public static final Point ZERO = new Point(0);

    private static final int USE_UNIT = 100;

    @Column(name = "point")
    private int value;

    public Point(int value) {
        if (value < 0) {
            throw new BusinessRuleException("사용 포인트는 0 이상이어야 합니다.");
        }
        this.value = value;
    }

    public Point plus(Point other) {
        return new Point(value + other.value);
    }

    /** 사용하고 남은 포인트. 100포인트 단위는 사용할 때만 지킨다. 적립한 포인트는 단위가 없다. */
    public Point use(Point usedPoint) {
        if (usedPoint.value % USE_UNIT != 0) {
            throw new BusinessRuleException("포인트는 100포인트 단위로 사용할 수 있습니다.");
        }
        if (usedPoint.value > value) {
            throw new BusinessRuleException("보유 포인트가 부족합니다.");
        }
        return new Point(value - usedPoint.value);
    }

    /** 1포인트는 1원이다. */
    public int toWon() {
        return value;
    }

    /** 응답 출력용 값. */
    public int value() {
        return value;
    }
}
