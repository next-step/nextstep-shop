package nextstep.product.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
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

    /**
     * 테스트 편의용 부생성자. 운영 코드는 값 객체를 받는 주생성자를 쓴다.
     * 원시값을 값 객체로 바꿔 주생성자에 넘기므로 검증은 같다.
     */
    public Product(String name, int price, int stock) {
        this(new ProductName(name), new ProductPrice(price), new Stock(stock));
    }

    /** 주생성자. 검증된 값 객체만 받는다. 필드는 JPA 때문에 원시값으로 둔다. */
    public Product(ProductName name, ProductPrice price, Stock stock) {
        this.name = name.value();
        this.price = price.won();
        this.stock = stock.count();
    }

    /*
     * 아래 메서드는 저장된 원시값으로 값 객체를 다시 만든다. 값 객체가 규칙을 다시 확인하므로,
     * DB의 음수 재고나 음수 가격은 주문에서 등록 규칙의 사유로 거절된다. 도메인이 음수를 막으므로 정상 데이터에서는 생기지 않는다.
     */

    /** 재고가 수량보다 적으면 예외를 던진다. */
    public void checkStock(Quantity quantity) {
        new Stock(stock).checkAvailable(quantity);
    }

    /** 단가에 수량을 곱한 금액을 돌려준다. */
    public Money calculatePrice(Quantity quantity) {
        return new ProductPrice(price).totalFor(quantity);
    }

    /** 재고를 차감한다. 재고가 수량보다 적으면 예외를 던진다. */
    public void decreaseStock(Quantity quantity) {
        Stock remaining = new Stock(stock).decrease(quantity);
        this.stock = remaining.count();
    }
}
