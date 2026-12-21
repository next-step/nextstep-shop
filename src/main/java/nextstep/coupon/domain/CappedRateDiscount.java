package nextstep.coupon.domain;

import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;

/** 할인 한도가 있는 정률 할인. 할인율로 계산한 할인 금액이 한도를 넘으면 한도만큼만 할인한다. */
public class CappedRateDiscount implements CouponPolicy {

    private final int rate;
    private final int maxDiscount;

    public CappedRateDiscount(int rate, int maxDiscount) {
        this.rate = rate;
        this.maxDiscount = maxDiscount;
    }

    @Override
    public OrderAmount apply(OrderAmount orderAmount, Grade grade) {
        return orderAmount.discountByRate(rate, maxDiscount);
    }
}
