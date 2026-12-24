package nextstep.product.domain;

/** 상품과 수량 한 쌍. */
public record ProductQuantity(Product product, int quantity) {

    public void checkStock() {
        product.checkStock(quantity);
    }

    public int price() {
        return product.calculatePrice(quantity);
    }

    public void decreaseStock() {
        product.decreaseStock(quantity);
    }
}
