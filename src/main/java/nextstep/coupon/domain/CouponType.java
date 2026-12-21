package nextstep.coupon.domain;

import java.util.Arrays;

/** 쿠폰 종류 코드(DB의 type 값)와 할인 규칙의 연결. */
public enum CouponType {
    FIXED_AMOUNT(1) {
        @Override
        CouponPolicy policy(DiscountTerms terms) {
            return new FixedAmountDiscount(terms.amount());
        }
    },
    RATE(2) {
        @Override
        CouponPolicy policy(DiscountTerms terms) {
            return new RateDiscount(terms.rate());
        }
    },
    FREE_SHIPPING(3) {
        @Override
        CouponPolicy policy(DiscountTerms terms) {
            return new FreeShipping();
        }
    },
    CAPPED_RATE(4) {
        @Override
        CouponPolicy policy(DiscountTerms terms) {
            return new CappedRateDiscount(terms.rate(), terms.maxDiscountAmount());
        }
    };

    private final int code;

    CouponType(int code) {
        this.code = code;
    }

    abstract CouponPolicy policy(DiscountTerms terms);

    /** 코드에 맞는 할인 규칙. 처리하지 않는 코드는 할인 없음이다. */
    static CouponPolicy policyOf(int code, DiscountTerms terms) {
        return Arrays.stream(values())
                .filter(couponType -> couponType.code == code)
                .findFirst()
                .map(couponType -> couponType.policy(terms))
                .orElseGet(NoDiscount::new);
    }
}
