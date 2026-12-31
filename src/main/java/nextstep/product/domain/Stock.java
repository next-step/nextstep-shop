package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;

/** 보유 재고. 주문 수량과 달리 0개를 허용한다. */
public record Stock(int count) {

    public Stock {
        if (count < 0) {
            throw new BusinessRuleException("상품 재고는 0개 이상이어야 합니다.");
        }
    }

    public void checkAvailable(Quantity quantity) {
        if (count < quantity.count()) {
            throw new BusinessRuleException("재고가 부족합니다.");
        }
    }

    public Stock decrease(Quantity quantity) {
        checkAvailable(quantity);
        return new Stock(count - quantity.count());
    }
}
