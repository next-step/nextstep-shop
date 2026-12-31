package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;

/** 쿠폰 등록에 사용하는 비어 있지 않은 코드. */
public record CouponCode(String value) {

    public CouponCode {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException("쿠폰 코드는 비어 있을 수 없습니다.");
        }
    }
}
