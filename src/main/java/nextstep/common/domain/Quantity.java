package nextstep.common.domain;

/** 수량. 주문 수량이자 재고에서 빠질 수량이다. 주문과 상품이 함께 쓰는 공유 커널이다. */
public record Quantity(int value) {
}
