package nextstep.order.application;

import nextstep.order.domain.CouponPolicy;

/** 쿠폰 코드로 할인 정책을 찾는다. 주문이 정한 포트이고, 쿠폰 컨텍스트가 구현한다. */
public interface CouponPolicies {

    /** 쿠폰 코드가 null이면 할인 없음. 등록되지 않은 코드면 null을 돌려준다(레거시 동작: 주문할 때 NullPointerException). */
    CouponPolicy policyOf(String couponCode);
}
