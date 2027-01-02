package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;
import nextstep.order.domain.CouponPolicy;
import nextstep.order.domain.OrderAmount;

/**
 * 무료 배송: 금액은 할인하지 않고 배송비만 없앤다.
 * 할인 전 상품 금액 합계가 10,000원 이상일 때만 적용된다.
 * 배송비가 이미 면제되는 등급(VIP)은 쓸 수 없다. 주문을 만들 때 checkUsableBy로 거절한다.
 */
public record FreeShipping() implements CouponPolicy {

    private static final Money MINIMUM_PRODUCT_TOTAL = new Money(10_000);

    @Override
    public void checkUsableBy(Grade grade) {
        if (grade.isShippingFree()) {
            throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }
    }

    @Override
    public OrderAmount applyTo(OrderAmount amount, Grade grade) {
        if (amount.isProductTotalLessThan(MINIMUM_PRODUCT_TOTAL)) {
            return amount;
        }
        return amount.freeShipping();
    }
}
