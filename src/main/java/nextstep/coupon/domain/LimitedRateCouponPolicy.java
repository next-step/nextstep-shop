package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;

/** 한도 정률 쿠폰: 정률 쿠폰과 같이 할인하되, 할인 금액은 한도를 넘지 않는다. 원 단위 미만은 버린다. */
public record LimitedRateCouponPolicy(DiscountRate rate, Money maxDiscount) implements CouponPolicy {

    public LimitedRateCouponPolicy(int rate, int maxDiscount) {
        this(new DiscountRate(rate), new Money(maxDiscount));
    }

    @Override
    public CouponDiscount discount(Money discountedTotal, Money originalTotal, Grade grade) {
        return new CouponDiscount(rate.amountOf(discountedTotal).min(maxDiscount));
    }
}
