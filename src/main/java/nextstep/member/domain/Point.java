package nextstep.member.domain;

import nextstep.common.domain.Money;

/**
 * 포인트. 0 이상의 불변 값 객체다. 1포인트는 1원이다.
 * 넘치는 계산은 조용히 값이 돌아가지 않고 ArithmeticException을 던진다.
 */
public record Point(int value) {

    public static final Point ZERO = new Point(0);

    public Point {
        if (value < 0) {
            throw new IllegalArgumentException("포인트는 0 이상이어야 합니다: " + value);
        }
    }

    public Point plus(Point other) {
        return new Point(Math.addExact(value, other.value));
    }

    /** 뺄 포인트가 더 크면 IllegalArgumentException이 난다. */
    public Point minus(Point other) {
        return new Point(value - other.value);
    }

    public boolean isLessThan(Point other) {
        return value < other.value;
    }

    public Money toMoney() {
        return new Money(value);
    }
}
