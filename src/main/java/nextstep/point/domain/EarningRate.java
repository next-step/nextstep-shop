package nextstep.point.domain;

import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;

/** 등급별 포인트 적립률(퍼센트). 일반 1%, 골드 2%, VIP 3%. */
public record EarningRate(int percent) {

    public EarningRate(Grade grade) {
        this(percentOf(grade));
    }

    /** 적립 대상 금액에 적립률을 곱한 적립 포인트. 1포인트 미만은 버린다. */
    public Point earn(Money amount) {
        return new Point(amount.percent(percent).toInt());
    }

    private static int percentOf(Grade grade) {
        return switch (grade) {
            case NORMAL -> 1;
            case GOLD -> 2;
            case VIP -> 3;
        };
    }
}
