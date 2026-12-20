package nextstep.coupon.domain;

import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;

/**
 * 쿠폰 종류마다 다른 할인 규칙.
 * 새 쿠폰 종류는 이 인터페이스의 구현을 추가하고 CouponType에 등록한다.
 */
public interface CouponPolicy {

    OrderAmount apply(OrderAmount orderAmount, Grade grade);

    /** 할인 전 상품 금액으로 바로 적용한다. */
    default OrderAmount apply(int productTotal, Grade grade) {
        return apply(new OrderAmount(productTotal), grade);
    }
}
