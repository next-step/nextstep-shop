package nextstep.order.application;

/** 주문이 끝났다는 사실. 커밋 뒤에 알림을 보내는 데 쓴다. */
public record OrderCompleted(String email, int total) {
}
