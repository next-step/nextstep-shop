package nextstep.order.domain;

import java.util.List;

/** 주문 줄 목록. */
public class OrderLines {

    private final List<OrderLine> orderLines;

    public OrderLines(List<OrderLine> orderLines) {
        this.orderLines = List.copyOf(orderLines);
    }

    /** 줄마다 재고를 따로 확인한다. 한 줄이라도 부족하면 예외가 발생한다. */
    public void validateStock() {
        for (OrderLine orderLine : orderLines) {
            orderLine.validateStock();
        }
    }

    /** 할인 전 상품 금액의 합계. */
    public int totalPrice() {
        int total = 0;
        for (OrderLine orderLine : orderLines) {
            total += orderLine.price();
        }
        return total;
    }

    public void decreaseStock() {
        for (OrderLine orderLine : orderLines) {
            orderLine.decreaseStock();
        }
    }
}
