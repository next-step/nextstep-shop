package nextstep.order.domain;

import java.util.List;

/** 주문 줄 목록. */
public class OrderLines {

    private final List<OrderLine> orderLines;

    public OrderLines(List<OrderLine> orderLines) {
        this.orderLines = List.copyOf(orderLines);
    }

    /** 줄마다 재고를 확인하면서 할인 전 상품 금액을 더한다. */
    public int totalPrice() {
        int total = 0;
        for (OrderLine orderLine : orderLines) {
            orderLine.validateStock();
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
