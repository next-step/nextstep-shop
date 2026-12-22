package nextstep.order.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nextstep.order.application.OrderResult;

@Getter
@AllArgsConstructor
public class OrderResponse {

    private int total;
    private int usedPoint;
    private int earnedPoint;

    public OrderResponse(OrderResult result) {
        this(result.total(), result.usedPoint(), result.earnedPoint());
    }
}
