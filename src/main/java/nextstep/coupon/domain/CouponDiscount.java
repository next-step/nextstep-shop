package nextstep.coupon.domain;

import nextstep.common.domain.Money;

/**
 * 쿠폰이 정한 할인 결과. 불변 값 객체다.
 * amount: 할인 금액, freeShipping: 배송비 면제 여부.
 * 할인 금액을 결제 금액까지만 자르는 일과 배송비 계산은 주문이 맡는다.
 */
public record CouponDiscount(Money amount, boolean freeShipping) {

    /** 금액만 할인하는 결과. */
    public CouponDiscount(Money amount) {
        this(amount, false);
    }
}
