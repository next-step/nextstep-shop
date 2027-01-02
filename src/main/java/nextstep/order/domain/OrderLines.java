package nextstep.order.domain;

import nextstep.common.domain.Money;

import java.util.List;

/** 한 주문에 담긴 주문 항목들. */
public class OrderLines {

    private final List<OrderLine> lines;

    public OrderLines(List<OrderLine> lines) {
        this.lines = List.copyOf(lines);
    }

    /** 할인 전 상품 금액 합계: 상품 가격 × 수량의 합. */
    public Money productTotal() {
        return lines.stream()
                .map(OrderLine::amount)
                .reduce(Money.ZERO, Money::plus);
    }
}
