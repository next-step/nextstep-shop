package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;

/** 정률 쿠폰: 등급 할인 후 금액에서 할인율만큼 할인한다. 원 단위 미만은 버린다. */
public record FixedRateCouponPolicy(DiscountRate rate) implements CouponPolicy {

    public FixedRateCouponPolicy(int rate) {
        this(new DiscountRate(rate));
    }

    @Override
    public CouponDiscount discount(Money discountedTotal, Money originalTotal, Grade grade) {
        return new CouponDiscount(rate.amountOf(discountedTotal));
    }
}
