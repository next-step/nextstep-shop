package nextstep.order.ui;

import lombok.Getter;
import nextstep.order.application.OrderResult;

@Getter
public class OrderResponse {

    private final int total;
    private final int usedPoint;
    private final int earnedPoint;

    public OrderResponse(OrderResult result) {
        this(result.total().toInt(), result.usedPoint().toInt(), result.earnedPoint().toInt());
    }

    public OrderResponse(int total, int usedPoint, int earnedPoint) {
        this.total = total;
        this.usedPoint = usedPoint;
        this.earnedPoint = earnedPoint;
    }
}
