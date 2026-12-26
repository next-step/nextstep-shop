package nextstep.order.domain;

import nextstep.common.domain.Money;
import nextstep.coupon.domain.CouponPolicy;
import nextstep.member.domain.Grade;

import java.time.LocalDate;

/** 주문 도메인 객체. 상품 금액 합계에서 최종 결제 금액을 계산한다. */
public final class Order {

    private final Grade grade;
    private final Money originalTotal;
    private final OrderPricingPolicies policies;

    public Order(Grade grade, Money originalTotal, CouponPolicy couponPolicy) {
        this(grade, originalTotal, new OrderPricingPolicies(couponPolicy));
    }

    public Order(Grade grade, Money originalTotal, OrderPricingPolicies policies) {
        this.grade = grade;
        this.originalTotal = originalTotal;
        this.policies = policies;
    }

    /** 등급 할인 → 쿠폰 → 배송비 → 일요일 할인 순서로 최종 결제 금액을 계산한다. */
    public Money calculateTotal(LocalDate orderDate) {
        OrderPricing pricing = new OrderPricing(originalTotal, grade.applyDiscount(originalTotal), false);
        OrderPricing priced = policies.apply(pricing, grade, orderDate);
        return priced.total();
    }
}
