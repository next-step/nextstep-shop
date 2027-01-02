package nextstep.member.domain;

import nextstep.common.domain.Money;

/** 회원 등급. 등급마다 할인율과 배송비 면제 여부가 정해져 있다. 등급별 포인트 적립률은 포인트 컨텍스트(EarningRate)가 정한다. */
public enum Grade {
    NORMAL(1.0, false),
    GOLD(0.95, false),
    VIP(0.9, true);

    private final double payRatio;
    private final boolean shippingFree;

    Grade(double payRatio, boolean shippingFree) {
        this.payRatio = payRatio;
        this.shippingFree = shippingFree;
    }

    /** 등급 할인을 적용한 금액. 원 미만은 버린다. */
    public Money discount(Money money) {
        return money.times(payRatio);
    }

    public boolean isShippingFree() {
        return shippingFree;
    }
}
