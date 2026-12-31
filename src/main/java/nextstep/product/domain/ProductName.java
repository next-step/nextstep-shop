package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;

/** 상품 이름. 비어 있을 수 없는 불변 값 객체다. */
public record ProductName(String value) {

    public ProductName {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException("상품 이름은 비어 있을 수 없습니다.");
        }
    }
}
