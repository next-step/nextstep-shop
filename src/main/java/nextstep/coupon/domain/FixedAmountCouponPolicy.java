package nextstep.coupon.domain;

import nextstep.member.domain.Grade;

/** 정액 쿠폰: 할인 금액만큼 할인한다. */
public record FixedAmountCouponPolicy(int amount) implements CouponPolicy {

    @Override
    public CouponDiscount discount(int discountedTotal, int originalTotal, Grade grade) {
        return new CouponDiscount(amount);
    }
}
