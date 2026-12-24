package nextstep.order.domain;

import nextstep.coupon.domain.CouponDiscount;

/**
 * 주문 금액 계산 중간 결과. 불변 값 객체다.
 * originalTotal: 할인 전 상품 금액 합계, total: 현재까지 계산된 결제 금액,
 * freeShipping: 무료 배송 쿠폰으로 배송비가 면제됐는지 여부
 */
public record OrderPricing(int originalTotal, int total, boolean freeShipping) {

    /**
     * 현재 금액을 넘는 할인은 현재 금액까지만 적용한다. 결제 금액은 0원 미만이 되지 않는다.
     * 음수 할인은 결제 금액을 늘리므로 거부한다.
     */
    public OrderPricing discount(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("할인 금액은 0원 이상이어야 합니다: " + amount);
        }
        return new OrderPricing(originalTotal, total - Math.min(amount, total), freeShipping);
    }

    /** 쿠폰 할인 결과를 적용한다. 할인 금액은 현재 금액까지만 적용하고, 배송비 면제를 표시한다. */
    public OrderPricing applyCoupon(CouponDiscount coupon) {
        OrderPricing discounted = discount(coupon.amount());
        if (coupon.freeShipping()) {
            return discounted.markFreeShipping();
        }
        return discounted;
    }

    public OrderPricing addFee(int fee) {
        return new OrderPricing(originalTotal, total + fee, freeShipping);
    }

    public OrderPricing markFreeShipping() {
        return new OrderPricing(originalTotal, total, true);
    }
}
