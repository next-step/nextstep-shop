package nextstep.coupon.domain;

import nextstep.member.domain.Grade;
import nextstep.order.domain.CouponPolicy;
import nextstep.order.domain.OrderAmount;

/** 정률 할인: 결제 금액에서 할인율만큼 뺀다. */
public record RateDiscount(int percent) implements CouponPolicy {

    @Override
    public OrderAmount applyTo(OrderAmount amount, Grade grade) {
        return amount.percentOff(percent);
    }
}
