package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;

/** 무료 배송. 할인 전 상품 금액이 기준 이상이면 배송비를 면제한다. VIP 회원은 쓸 수 없다. */
public class FreeShipping implements CouponPolicy {

    private static final int MINIMUM_PRODUCT_TOTAL = 10_000;

    @Override
    public OrderAmount apply(OrderAmount orderAmount, Grade grade) {
        if (grade.isVip()) {
            throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }
        return orderAmount.freeShippingFrom(MINIMUM_PRODUCT_TOTAL);
    }
}
