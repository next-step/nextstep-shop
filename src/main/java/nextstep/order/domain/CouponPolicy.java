package nextstep.order.domain;

import nextstep.member.domain.Grade;

/**
 * 주문 금액에 적용하는 할인 정책. 주문이 정한 약속이고, 쿠폰 컨텍스트가 종류마다 구현한다(의존성 역전).
 * 주문은 쿠폰 종류를 모른다. 새 쿠폰 종류는 쿠폰 컨텍스트에서 이 인터페이스를 구현하고 CouponKind에 등록한다.
 */
public interface CouponPolicy {

    OrderAmount applyTo(OrderAmount amount, Grade grade);

    /** 이 등급이 쓸 수 있는 쿠폰인지 검사한다. 쓸 수 없으면 주문을 거절한다. 기본은 모든 등급이 쓸 수 있다. */
    default void checkUsableBy(Grade grade) {
    }
}
