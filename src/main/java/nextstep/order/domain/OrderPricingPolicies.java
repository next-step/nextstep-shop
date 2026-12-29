package nextstep.order.domain;

import nextstep.coupon.domain.CouponContext;
import nextstep.coupon.domain.CouponDiscount;
import nextstep.coupon.domain.CouponPolicy;
import nextstep.member.domain.Grade;

import java.time.LocalDate;

/** 쿠폰, 배송비, 일요일 할인을 이어서 적용하는 가격 정책. */
public final class OrderPricingPolicies {

    /** 기본 배송비와 일요일 할인 정책은 불변이라 주문마다 새로 만들지 않고 함께 쓴다. */
    private static final ShippingFeePolicy DEFAULT_SHIPPING_FEE_POLICY = new ShippingFeePolicy();
    private static final SundayDiscountPolicy DEFAULT_SUNDAY_DISCOUNT_POLICY = new SundayDiscountPolicy();

    private final CouponPolicy couponPolicy;
    private final ShippingFeePolicy shippingFeePolicy;
    private final SundayDiscountPolicy sundayDiscountPolicy;

    public OrderPricingPolicies(CouponPolicy couponPolicy) {
        this(couponPolicy, DEFAULT_SHIPPING_FEE_POLICY, DEFAULT_SUNDAY_DISCOUNT_POLICY);
    }

    public OrderPricingPolicies(
            CouponPolicy couponPolicy,
            ShippingFeePolicy shippingFeePolicy,
            SundayDiscountPolicy sundayDiscountPolicy
    ) {
        this.couponPolicy = couponPolicy;
        this.shippingFeePolicy = shippingFeePolicy;
        this.sundayDiscountPolicy = sundayDiscountPolicy;
    }

    public OrderPricing apply(OrderPricing pricing, Grade grade, LocalDate orderDate) {
        CouponContext couponContext = new CouponContext(pricing.total(), pricing.originalTotal(), grade.isVip());
        CouponDiscount coupon = couponPolicy.discount(couponContext);
        OrderPricing discounted = pricing.applyCoupon(coupon);
        OrderPricing withFee = shippingFeePolicy.apply(discounted, grade);
        return sundayDiscountPolicy.apply(withFee, orderDate);
    }
}
