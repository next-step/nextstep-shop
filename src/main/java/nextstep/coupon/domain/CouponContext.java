package nextstep.coupon.domain;

import nextstep.common.domain.Money;

/** 쿠폰 적용에 필요한 등급 할인 후 금액, 할인 전 상품 합계, VIP 여부. */
public record CouponContext(Money discountedTotal, Money originalTotal, boolean vipMember) {
}
