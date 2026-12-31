package nextstep.fixture;

import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.CouponType;

/**
 * 테스트용 쿠폰 빌더. 쿠폰 종류 번호는 빌더 안에 숨긴다(CouponType).
 * <pre>
 * Coupon fixed = aCoupon().fixedAmount(6_000).build();   // 정액
 * Coupon rate  = aCoupon().rate(10).build();             // 정률 10%
 * </pre>
 */
public class CouponBuilder {

    private static final int FIXED_AMOUNT = CouponType.FIXED_AMOUNT.code();
    private static final int FIXED_RATE = CouponType.FIXED_RATE.code();
    private static final int FREE_SHIPPING = CouponType.FREE_SHIPPING.code();

    private String code = "COUPON-001";
    private int type = FIXED_AMOUNT;
    private int amount = 1_000;
    private int rate = 0;

    public static CouponBuilder aCoupon() {
        return new CouponBuilder();
    }

    public CouponBuilder code(String code) {
        this.code = code;
        return this;
    }

    public CouponBuilder fixedAmount(int amount) {
        this.type = FIXED_AMOUNT;
        this.amount = amount;
        this.rate = 0;
        return this;
    }

    public CouponBuilder rate(int rate) {
        this.type = FIXED_RATE;
        this.rate = rate;
        this.amount = 0;
        return this;
    }

    public CouponBuilder freeShipping() {
        this.type = FREE_SHIPPING;
        this.amount = 0;
        this.rate = 0;
        return this;
    }

    public Coupon build() {
        return new Coupon(code, type, amount, rate, 0);
    }
}
