package nextstep.product.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int price;

    private int stock;

    public Product(String name, int price, int stock) {
        requireName(name);
        requireNotNegative(price, "상품 가격은 0원 이상이어야 합니다.");
        requireNotNegative(stock, "상품 재고는 0개 이상이어야 합니다.");
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    /** 재고가 수량보다 적으면 예외를 던진다. */
    public void checkStock(Quantity quantity) {
        if (stock < quantity.count()) {
            throw new BusinessRuleException("재고가 부족합니다.");
        }
    }

    /** 단가에 수량을 곱한 금액을 돌려준다. */
    public Money calculatePrice(Quantity quantity) {
        return new Money(price).times(quantity.count());
    }

    /** 재고를 차감한다. 재고가 수량보다 적으면 예외를 던진다. */
    public void decreaseStock(Quantity quantity) {
        checkStock(quantity);
        this.stock -= quantity.count();
    }

    private static void requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("상품 이름은 비어 있을 수 없습니다.");
        }
    }

    private static void requireNotNegative(int value, String message) {
        if (value < 0) {
            throw new BusinessRuleException(message);
        }
    }
}
