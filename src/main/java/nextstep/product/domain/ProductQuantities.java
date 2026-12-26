package nextstep.product.domain;

import nextstep.common.domain.Money;

import java.util.List;

/** 상품과 수량 묶음 일급 컬렉션. 입력 순서를 유지하며 재고 확인, 금액 합계, 재고 차감을 맡는다. */
public final class ProductQuantities {

    private final List<ProductQuantity> quantities;

    public ProductQuantities(List<ProductQuantity> quantities) {
        this.quantities = List.copyOf(quantities);
    }

    /** 재고가 수량보다 적은 상품이 하나라도 있으면 예외를 던진다. */
    public void checkStocks() {
        for (ProductQuantity quantity : quantities) {
            quantity.checkStock();
        }
    }

    /** 가격 × 수량의 합. */
    public Money totalPrice() {
        return quantities.stream()
                .map(ProductQuantity::price)
                .reduce(Money.ZERO, Money::plus);
    }

    public void decreaseStocks() {
        for (ProductQuantity quantity : quantities) {
            quantity.decreaseStock();
        }
    }
}
