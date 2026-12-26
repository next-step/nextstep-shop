package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;

/** 쿠폰 없음 또는 알 수 없는 쿠폰 종류: 할인하지 않는다. */
public record NoEffectCouponPolicy() implements CouponPolicy {

    @Override
    public CouponDiscount discount(Money discountedTotal, Money originalTotal, Grade grade) {
        return new CouponDiscount(Money.ZERO);
    }
}
