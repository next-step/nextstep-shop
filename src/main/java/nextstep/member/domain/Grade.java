package nextstep.member.domain;

/** 회원 등급. 등급마다 할인율(%)을 가진다. */
public enum Grade {
    NORMAL(0),
    GOLD(5),
    VIP(10);

    private final int discountRate;

    Grade(int discountRate) {
        this.discountRate = discountRate;
    }

    /** 등급 할인을 적용한 금액을 돌려준다. 원 단위 미만은 버린다. 큰 금액에서 넘치지 않도록 long으로 계산한다. */
    public int applyDiscount(int amount) {
        return (int) ((long) amount * (100 - discountRate) / 100);
    }

    public boolean isVip() {
        return this == VIP;
    }
}
