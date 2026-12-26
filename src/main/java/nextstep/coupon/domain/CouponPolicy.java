package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;

/** 쿠폰이 주문 금액에 적용되는 규칙. 쿠폰 종류마다 구현체를 하나씩 둔다. */
public interface CouponPolicy {

    /**
     * 쿠폰의 할인 결과.
     *
     * @param discountedTotal 등급 할인 후 금액
     * @param originalTotal   상품 금액 합계(할인 전)
     * @param grade           회원 등급
     */
    CouponDiscount discount(Money discountedTotal, Money originalTotal, Grade grade);
}
