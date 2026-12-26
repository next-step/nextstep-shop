package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;

import java.util.Arrays;
import java.util.Optional;

/**
 * 쿠폰 종류. DB 칼럼과 API에서는 번호(code)로 주고받는다.
 * 새 종류는 상수 하나와 적용 규칙 하나를 더하면 된다.
 */
public enum CouponType {

    FIXED_AMOUNT(1) {
        @Override
        CouponPolicy policyOf(int amount, int rate, int maxDiscount) {
            return new FixedAmountCouponPolicy(amount);
        }
    },
    FIXED_RATE(2) {
        @Override
        CouponPolicy policyOf(int amount, int rate, int maxDiscount) {
            return new FixedRateCouponPolicy(rate);
        }
    },
    FREE_SHIPPING(3) {
        @Override
        CouponPolicy policyOf(int amount, int rate, int maxDiscount) {
            return new FreeShippingCouponPolicy();
        }
    },
    LIMITED_RATE(4) {
        @Override
        CouponPolicy policyOf(int amount, int rate, int maxDiscount) {
            return new LimitedRateCouponPolicy(rate, maxDiscount);
        }
    };

    private final int code;

    CouponType(int code) {
        this.code = code;
    }

    /** 번호의 쿠폰 종류. 모르는 번호면 등록을 거절한다. */
    public static CouponType from(int code) {
        return find(code)
                .orElseThrow(() -> new BusinessRuleException("알 수 없는 쿠폰 종류입니다: " + code));
    }

    /** 번호의 쿠폰 종류. DB에 이미 저장된 값을 읽을 때 쓴다. */
    public static Optional<CouponType> find(int code) {
        return Arrays.stream(values())
                .filter(type -> type.code == code)
                .findFirst();
    }

    public int code() {
        return code;
    }

    /** 이 종류의 적용 규칙. 종류마다 쓰지 않는 값은 무시한다. */
    abstract CouponPolicy policyOf(int amount, int rate, int maxDiscount);
}
