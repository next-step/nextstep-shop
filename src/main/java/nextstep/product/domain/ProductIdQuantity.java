package nextstep.product.domain;

/** 주문 요청의 상품 ID와 수량 한 쌍. 상품은 아직 읽지 않은 상태다. */
public record ProductIdQuantity(Long productId, Quantity quantity) {

    public ProductIdQuantity(Long productId, int quantity) {
        this(productId, new Quantity(quantity));
    }
}
