package nextstep.common.domain;

/**
 * 원 단위 금액. 0원 이상의 불변 값 객체다.
 * 넘치는 계산은 조용히 값이 돌아가지 않고 ArithmeticException을 던진다.
 */
public record Money(int won) {

    public static final Money ZERO = new Money(0);

    public Money {
        if (won < 0) {
            throw new IllegalArgumentException("금액은 0원 이상이어야 합니다: " + won);
        }
    }

    public Money plus(Money other) {
        return new Money(Math.addExact(won, other.won));
    }

    /** 뺄 금액이 더 크면 IllegalArgumentException이 난다. 0원까지만 빼려면 {@link #min}으로 먼저 자른다. */
    public Money minus(Money other) {
        return new Money(won - other.won);
    }

    public Money times(int multiplier) {
        return new Money(Math.multiplyExact(won, multiplier));
    }

    public Money min(Money other) {
        if (other.isLessThan(this)) {
            return other;
        }
        return this;
    }

    public boolean isLessThan(Money other) {
        return won < other.won;
    }

    public boolean isAtLeast(Money other) {
        return won >= other.won;
    }
}
