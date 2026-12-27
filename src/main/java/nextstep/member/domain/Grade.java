package nextstep.member.domain;

import nextstep.common.domain.Money;

/** 회원 등급. 등급마다 할인율(%)과 포인트 적립률(%)을 가진다. */
public enum Grade {
    NORMAL(0, 1),
    GOLD(5, 2),
    VIP(10, 3);

    private final int discountRate;
    private final int earnRate;

    Grade(int discountRate, int earnRate) {
        this.discountRate = discountRate;
        this.earnRate = earnRate;
    }

    /** 등급 할인을 적용한 금액을 돌려준다. 원 단위 미만은 버린다. 큰 금액에서 넘치지 않도록 long으로 계산한다. */
    public Money applyDiscount(Money amount) {
        return new Money((int) ((long) amount.won() * (100 - discountRate) / 100));
    }

    /** 적립 대상 금액에 적립률을 곱한 포인트를 돌려준다. 1포인트 미만은 버린다. 큰 금액에서 넘치지 않도록 long으로 계산한다. */
    public Point earnPoint(Money amount) {
        return new Point((int) ((long) amount.won() * earnRate / 100));
    }

    public boolean isVip() {
        return this == VIP;
    }
}
