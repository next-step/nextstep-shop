package nextstep.coupon.domain;

import nextstep.member.domain.Grade;
import nextstep.order.domain.CouponPolicy;
import nextstep.order.domain.OrderAmount;

/** 할인 없음: 쿠폰을 쓰지 않았거나 알 수 없는 종류의 쿠폰이다. 주문 금액에 영향을 주지 않는다. */
public record NoDiscount() implements CouponPolicy {

    @Override
    public OrderAmount applyTo(OrderAmount amount, Grade grade) {
        return amount;
    }
}
