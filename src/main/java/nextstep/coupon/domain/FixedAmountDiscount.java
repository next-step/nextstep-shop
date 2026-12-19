package nextstep.coupon.domain;

import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;

/** 정액 할인. 할인 금액이 주문 금액보다 커도 그대로 뺀다(음수 가능). */
public class FixedAmountDiscount implements CouponPolicy {

    private final int amount;

    public FixedAmountDiscount(int amount) {
        this.amount = amount;
    }

    @Override
    public OrderAmount apply(OrderAmount orderAmount, Grade grade) {
        return orderAmount.minus(amount);
    }
}
