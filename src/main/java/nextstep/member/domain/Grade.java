package nextstep.member.domain;

/** 회원 등급. */
public enum Grade {
    NORMAL(1.0, false, 1),
    GOLD(0.95, false, 2),
    VIP(0.9, true, 3);

    private static final int PERCENT = 100;

    private final double paymentRatio;
    private final boolean shippingFree;
    private final int earningRate;

    Grade(double paymentRatio, boolean shippingFree, int earningRate) {
        this.paymentRatio = paymentRatio;
        this.shippingFree = shippingFree;
        this.earningRate = earningRate;
    }

    /** 등급 할인 후 금액. 원 미만은 버린다. */
    public int discount(int amount) {
        return (int) (amount * paymentRatio);
    }

    /** 적립 대상 금액으로 받는 포인트. 1포인트 미만은 버린다. */
    public Point earnedPoint(int earningAmount) {
        return new Point(earningAmount * earningRate / PERCENT);
    }

    public boolean isShippingFree() {
        return shippingFree;
    }

    public boolean isVip() {
        return this == VIP;
    }
}
