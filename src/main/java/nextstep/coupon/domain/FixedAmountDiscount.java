package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;
import nextstep.order.domain.CouponPolicy;
import nextstep.order.domain.OrderAmount;

/** 정액 할인: 결제 금액에서 쿠폰 금액을 뺀다. */
public record FixedAmountDiscount(Money discount) implements CouponPolicy {

    @Override
    public OrderAmount applyTo(OrderAmount amount, Grade grade) {
        return amount.discount(discount);
    }
}
