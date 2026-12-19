package nextstep.coupon.domain;

import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;

/** 처리하지 않는 종류의 쿠폰. 아무것도 하지 않는다. */
public class NoDiscount implements CouponPolicy {

    @Override
    public OrderAmount apply(OrderAmount orderAmount, Grade grade) {
        return orderAmount;
    }
}
