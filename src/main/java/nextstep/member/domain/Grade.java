package nextstep.member.domain;

/** 회원 등급. */
public enum Grade {
    NORMAL(1.0, false),
    GOLD(0.95, false),
    VIP(0.9, true);

    private final double paymentRatio;
    private final boolean shippingFree;

    Grade(double paymentRatio, boolean shippingFree) {
        this.paymentRatio = paymentRatio;
        this.shippingFree = shippingFree;
    }

    /** 등급 할인 후 금액. 원 미만은 버린다. */
    public int discount(int amount) {
        return (int) (amount * paymentRatio);
    }

    public boolean isShippingFree() {
        return shippingFree;
    }

    public boolean isVip() {
        return this == VIP;
    }
}
