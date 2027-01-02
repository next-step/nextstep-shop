package nextstep.point.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;

/** 주문에 사용할 포인트. 0포인트 이상, 100포인트 단위로만 사용할 수 있다. */
public record PointUsage(Point point) {

    public static final PointUsage NONE = new PointUsage(Point.ZERO);

    private static final int UNIT = 100;

    public PointUsage {
        if (point.toInt() % UNIT != 0) {
            throw new BusinessRuleException("포인트는 100포인트 단위로 사용할 수 있습니다.");
        }
    }

    public PointUsage(int point) {
        this(notNegative(point));
    }

    /** 사용할 포인트만큼의 금액. 1포인트는 1원이다. */
    public Money toMoney() {
        return new Money(point.toInt());
    }

    /** Point는 0보다 작을 수 없으므로, 만들기 전에 사용 규칙 위반으로 거절한다. */
    private static Point notNegative(int point) {
        if (point < 0) {
            throw new BusinessRuleException("포인트는 0포인트 이상 사용할 수 있습니다.");
        }
        return new Point(point);
    }
}
