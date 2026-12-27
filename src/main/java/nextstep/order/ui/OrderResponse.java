package nextstep.order.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nextstep.order.domain.OrderPayment;

@Getter
@AllArgsConstructor
public class OrderResponse {

    private int total;
    private int usedPoint;
    private int earnedPoint;

    public static OrderResponse from(OrderPayment payment) {
        return new OrderResponse(
                payment.total().won(), payment.usedPoint().value(), payment.earnedPoint().value());
    }
}
