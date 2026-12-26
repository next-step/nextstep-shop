package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;

/** 주문 수량. 1개 이상인 불변 값 객체다. */
public record Quantity(int count) {

    public Quantity {
        if (count < 1) {
            throw new BusinessRuleException("수량은 1개 이상이어야 합니다.");
        }
    }
}
