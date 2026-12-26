package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 상품과 수량 묶음 일급 컬렉션. 입력 순서를 유지하며 재고 확인, 금액 합계, 재고 차감을 맡는다. */
public final class ProductQuantities {

    private final List<ProductQuantity> quantities;

    /** 같은 상품이 두 줄 이상이면 예외를 던진다. 한 주문 안에서 같은 상품은 같은 객체다. */
    public ProductQuantities(List<ProductQuantity> quantities) {
        checkNoDuplicateProduct(quantities);
        this.quantities = List.copyOf(quantities);
    }

    private static void checkNoDuplicateProduct(List<ProductQuantity> quantities) {
        Set<Product> products = new HashSet<>();
        for (ProductQuantity quantity : quantities) {
            if (!products.add(quantity.product())) {
                throw new BusinessRuleException("같은 상품을 여러 줄로 주문할 수 없습니다.");
            }
        }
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
