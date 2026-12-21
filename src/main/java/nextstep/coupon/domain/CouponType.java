package nextstep.coupon.domain;

/** 쿠폰 종류 코드(DB의 type 값)와 할인 규칙의 연결. */
public enum CouponType {
    FIXED_AMOUNT(1) {
        @Override
        CouponPolicy policy(int amount, int rate, int maxDiscountAmount) {
            return new FixedAmountDiscount(amount);
        }
    },
    RATE(2) {
        @Override
        CouponPolicy policy(int amount, int rate, int maxDiscountAmount) {
            return new RateDiscount(rate);
        }
    },
    FREE_SHIPPING(3) {
        @Override
        CouponPolicy policy(int amount, int rate, int maxDiscountAmount) {
            return new FreeShipping();
        }
    },
    CAPPED_RATE(4) {
        @Override
        CouponPolicy policy(int amount, int rate, int maxDiscountAmount) {
            return new CappedRateDiscount(rate, maxDiscountAmount);
        }
    };

    private final int code;

    CouponType(int code) {
        this.code = code;
    }

    abstract CouponPolicy policy(int amount, int rate, int maxDiscountAmount);

    /** 코드에 맞는 할인 규칙. 처리하지 않는 코드는 할인 없음이다. */
    static CouponPolicy policyOf(int code, int amount, int rate, int maxDiscountAmount) {
        for (CouponType couponType : values()) {
            if (couponType.code == code) {
                return couponType.policy(amount, rate, maxDiscountAmount);
            }
        }
        return new NoDiscount();
    }
}
