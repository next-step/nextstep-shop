package nextstep.product.application;

import nextstep.common.domain.Quantity;

/** 상품과 수량. 다른 컨텍스트가 재고 확인·차감을 요청할 때 쓴다. */
public record ProductQuantity(Long productId, Quantity quantity) {

    public ProductQuantity(Long productId, int quantity) {
        this(productId, new Quantity(quantity));
    }
}
