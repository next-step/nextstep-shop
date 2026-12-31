package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;

/** 상품 한 개의 가격(원). 무료 상품은 가격이 0원이다. */
public record ProductPrice(int won) {

    public ProductPrice {
        if (won < 0) {
            throw new BusinessRuleException("상품 가격은 0원 이상이어야 합니다.");
        }
    }

    public Money totalFor(Quantity quantity) {
        Money unitPrice = new Money(won);
        return unitPrice.times(quantity.count());
    }
}
