package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;
import nextstep.order.domain.CouponPolicy;
import nextstep.order.domain.OrderAmount;

/** 할인 한도가 있는 정률 할인: 결제 금액에서 할인율만큼 빼되, 할인액은 할인 한도를 넘지 않는다. */
public record LimitedRateDiscount(int percent, Money limit) implements CouponPolicy {

    @Override
    public OrderAmount applyTo(OrderAmount amount, Grade grade) {
        return amount.percentOff(percent, limit);
    }
}
