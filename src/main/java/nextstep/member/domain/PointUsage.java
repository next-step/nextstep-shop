package nextstep.member.domain;

import nextstep.common.domain.BusinessRuleException;

/** 주문에서 사용할 포인트. 0 이상이고 100포인트 단위다. 보유 포인트와 결제 금액은 회원과 주문이 확인한다. */
public record PointUsage(int value) {

    public static final PointUsage NONE = new PointUsage(0);

    private static final int UNIT = 100;

    public PointUsage {
        if (value < 0) {
            throw new BusinessRuleException("사용할 포인트는 0 이상이어야 합니다.");
        }
        if (value % UNIT != 0) {
            throw new BusinessRuleException("포인트는 100포인트 단위로 사용할 수 있습니다.");
        }
    }

    public Point point() {
        return new Point(value);
    }
}
