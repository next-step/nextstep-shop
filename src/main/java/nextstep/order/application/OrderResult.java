package nextstep.order.application;

/** 주문 결과. total은 결제 금액이다. */
public record OrderResult(int total, int usedPoint, int earnedPoint) {
}
