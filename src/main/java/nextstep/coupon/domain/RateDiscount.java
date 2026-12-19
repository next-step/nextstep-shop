package nextstep.coupon.domain;

import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;

/** 정률 할인. */
public class RateDiscount implements CouponPolicy {

    private final int rate;

    public RateDiscount(int rate) {
        this.rate = rate;
    }

    @Override
    public OrderAmount apply(OrderAmount orderAmount, Grade grade) {
        return orderAmount.discountByRate(rate);
    }
}
