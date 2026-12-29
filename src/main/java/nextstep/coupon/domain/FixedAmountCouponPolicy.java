package nextstep.coupon.domain;

import nextstep.common.domain.Money;

/** 정액 쿠폰: 할인 금액만큼 할인한다. */
public record FixedAmountCouponPolicy(Money amount) implements CouponPolicy {

    public FixedAmountCouponPolicy(int amount) {
        this(new Money(amount));
    }

    @Override
    public CouponDiscount discount(CouponContext context) {
        return new CouponDiscount(amount);
    }
}
