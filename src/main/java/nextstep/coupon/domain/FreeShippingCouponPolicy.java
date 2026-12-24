package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.member.domain.Grade;

/** 무료 배송 쿠폰: 할인 전 금액이 1만원 이상이면 배송비를 면제한다. VIP는 사용할 수 없다. */
public record FreeShippingCouponPolicy() implements CouponPolicy {

    private static final int MINIMUM_ORIGINAL_TOTAL = 10_000;

    @Override
    public CouponDiscount discount(int discountedTotal, int originalTotal, Grade grade) {
        if (grade.isVip()) {
            throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }
        return new CouponDiscount(0, originalTotal >= MINIMUM_ORIGINAL_TOTAL);
    }
}
