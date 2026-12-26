package nextstep.product.domain;

import nextstep.common.domain.Money;

/** 상품과 수량 한 쌍. */
public record ProductQuantity(Product product, Quantity quantity) {

    public ProductQuantity(Product product, int quantity) {
        this(product, new Quantity(quantity));
    }

    public void checkStock() {
        product.checkStock(quantity);
    }

    public Money price() {
        return product.calculatePrice(quantity);
    }

    public void decreaseStock() {
        product.decreaseStock(quantity);
    }
}
