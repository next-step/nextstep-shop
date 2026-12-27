package nextstep.order.domain;

import nextstep.common.domain.Money;
import nextstep.member.domain.Point;

/**
 * 주문 계산 결과. 불변 값 객체다.
 * total: 최종 결제 금액, usedPoint: 사용한 포인트, earnedPoint: 적립할 포인트
 */
public record OrderPayment(Money total, Point usedPoint, Point earnedPoint) {
}
