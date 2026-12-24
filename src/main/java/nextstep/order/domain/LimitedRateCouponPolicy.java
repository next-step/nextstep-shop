package nextstep.order.domain;

import nextstep.member.domain.Grade;

/** 한도 정률 쿠폰: 현재 금액의 할인율만큼 빼되, 할인 금액은 한도를 넘지 않는다. 원 단위 미만은 버린다. */
public record LimitedRateCouponPolicy(int rate, int maxDiscount) implements CouponPolicy {

    @Override
    public OrderPricing apply(OrderPricing pricing, Grade grade) {
        return pricing.discount(Math.min(pricing.rateOf(rate), maxDiscount));
    }
}
