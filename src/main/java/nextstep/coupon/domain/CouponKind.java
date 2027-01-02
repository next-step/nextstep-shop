package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import nextstep.order.domain.CouponPolicy;

import java.util.Arrays;

/**
 * 쿠폰 종류. DB에는 종류 번호(type)로 저장된다.
 * 새 쿠폰 종류를 추가하려면 CouponPolicy 구현을 만들고 여기에 상수 하나를 더한다.
 */
public enum CouponKind {
    FIXED_AMOUNT(1) {
        @Override
        CouponPolicy policy(int amount, int rate) {
            return new FixedAmountDiscount(new Money(amount));
        }
    },
    RATE(2) {
        @Override
        CouponPolicy policy(int amount, int rate) {
            return new RateDiscount(rate);
        }
    },
    FREE_SHIPPING(3) {
        @Override
        CouponPolicy policy(int amount, int rate) {
            return new FreeShipping();
        }
    },
    /** 할인 한도가 있는 정률 할인. 할인 한도는 amount에 담는다. */
    RATE_WITH_LIMIT(4) {
        @Override
        CouponPolicy policy(int amount, int rate) {
            return new LimitedRateDiscount(rate, new Money(amount));
        }
    };

    private static final CouponPolicy UNKNOWN = new NoDiscount();

    private final int type;

    CouponKind(int type) {
        this.type = type;
    }

    abstract CouponPolicy policy(int amount, int rate);

    /** 종류 번호에 맞는 할인 정책. 모르는 번호면 할인하지 않는 정책을 돌려준다. */
    static CouponPolicy policyOf(int type, int amount, int rate) {
        return Arrays.stream(values())
                .filter(kind -> kind.type == type)
                .findFirst()
                .map(kind -> kind.policy(amount, rate))
                .orElse(UNKNOWN);
    }
}
