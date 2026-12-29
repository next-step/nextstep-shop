package nextstep.coupon.domain;

import nextstep.common.domain.Money;

/** 쿠폰 없음 또는 알 수 없는 쿠폰 종류: 할인하지 않는다. */
public record NoEffectCouponPolicy() implements CouponPolicy {

    @Override
    public CouponDiscount discount(CouponContext context) {
        return new CouponDiscount(Money.ZERO);
    }
}
