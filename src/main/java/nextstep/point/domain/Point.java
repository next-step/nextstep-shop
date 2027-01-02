package nextstep.point.domain;

import java.util.Objects;

/** 포인트. 불변이며 1포인트는 1원이다. 0보다 작을 수 없다. */
public final class Point {

    public static final Point ZERO = new Point(0);

    private final int value;

    public Point(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("포인트는 0보다 작을 수 없습니다: " + value);
        }
        this.value = value;
    }

    public Point plus(Point other) {
        return new Point(value + other.value);
    }

    public Point minus(Point other) {
        return new Point(value - other.value);
    }

    public boolean isLessThan(Point other) {
        return value < other.value;
    }

    public int toInt() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point point)) return false;
        return value == point.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value + "P";
    }
}
