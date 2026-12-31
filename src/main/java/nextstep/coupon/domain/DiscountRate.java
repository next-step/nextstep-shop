package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;

/** 할인율(%). 0 이상 100 이하의 불변 값 객체다. */
public record DiscountRate(int percent) {

    private static final int MAX_PERCENT = 100;

    public DiscountRate {
        if (percent < 0) {
            throw new BusinessRuleException("쿠폰 할인율은 0% 이상이어야 합니다.");
        }
        if (percent > MAX_PERCENT) {
            throw new BusinessRuleException("쿠폰 할인율은 100% 이하여야 합니다.");
        }
    }

    /**
     * 금액에서 할인율에 해당하는 금액. 원 단위 미만은 버린다.
     * 할인율이 100% 이하라 결과는 원래 금액을 넘지 않는다. 곱셈만 넘치지 않도록 long으로 계산한다.
     */
    public Money amountOf(Money total) {
        return new Money((int) ((long) total.won() * percent / MAX_PERCENT));
    }
}
