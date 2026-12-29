package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;

/** 정액 쿠폰의 할인 금액(원). 0원 이상의 불변 값 객체다. */
public record CouponAmount(int won) {

    public CouponAmount {
        if (won < 0) {
            throw new BusinessRuleException("쿠폰 할인 금액은 0원 이상이어야 합니다.");
        }
    }
}
