package nextstep.order.domain;

import nextstep.common.domain.Money;
import nextstep.coupon.domain.CouponPolicy;
import nextstep.member.domain.Grade;
import nextstep.member.domain.PointUsage;

import java.time.LocalDate;

/** 주문 도메인 객체. 상품 금액 합계에서 최종 결제 금액과 적립 포인트를 계산한다. */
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

    /** 포인트를 쓰지 않을 때의 최종 결제 금액. */
    public Money calculateTotal(LocalDate orderDate) {
        return calculatePayment(orderDate, PointUsage.NONE).total();
    }

    /**
     * 등급 할인 → 쿠폰 → 배송비 → 일요일 할인 → 포인트 사용 순서로 최종 결제 금액을 계산하고,
     * 결제 금액에서 배송비를 뺀 금액으로 적립 포인트를 정한다.
     */
    public OrderPayment calculatePayment(LocalDate orderDate, PointUsage pointUsage) {
        OrderPricing pricing = new OrderPricing(originalTotal, grade.applyDiscount(originalTotal), false);
        OrderPricing priced = policies.apply(pricing, grade, orderDate);
        OrderPricing paid = priced.usePoint(pointUsage.point());
        return new OrderPayment(paid.total(), pointUsage.point(), grade.earnPoint(paid.earnableTotal()));
    }
}
