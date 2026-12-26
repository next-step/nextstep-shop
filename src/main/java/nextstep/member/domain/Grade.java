package nextstep.member.domain;

import nextstep.common.domain.Money;
import nextstep.point.domain.Point;

/** 회원 등급. 등급마다 할인율, 배송비 면제 여부, 포인트 적립률이 정해져 있다. */
public enum Grade {
    NORMAL(1.0, false, 1),
    GOLD(0.95, false, 2),
    VIP(0.9, true, 3);

    private final double payRatio;
    private final boolean shippingFree;
    private final int pointRate;

    Grade(double payRatio, boolean shippingFree, int pointRate) {
        this.payRatio = payRatio;
        this.shippingFree = shippingFree;
        this.pointRate = pointRate;
    }

    /** 등급 할인을 적용한 금액. 원 미만은 버린다. */
    public Money discount(Money money) {
        return money.times(payRatio);
    }

    public boolean isShippingFree() {
        return shippingFree;
    }

    /** 적립 대상 금액에 등급별 적립률(퍼센트)을 곱한 적립 포인트. 1포인트 미만은 버린다. */
    public Point earn(Money amount) {
        return new Point(amount.percent(pointRate).toInt());
    }
}
