package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;

/** 한도 정률 쿠폰의 할인 한도(원). 0원 이상의 불변 값 객체다. 0원은 한도가 없다는 뜻이다. */
public record DiscountLimit(int won) {

    public static final DiscountLimit NONE = new DiscountLimit(0);

    public DiscountLimit {
        if (won < 0) {
            throw new BusinessRuleException("쿠폰 할인 한도는 0원 이상이어야 합니다.");
        }
    }

    public boolean isNone() {
        return won == 0;
    }
}
