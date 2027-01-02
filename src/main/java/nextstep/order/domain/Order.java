package nextstep.order.domain;

import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;
import nextstep.point.domain.PointUsage;

import java.time.LocalDate;

/**
 * 주문. 결제 금액은 다음 순서로 계산한다.
 * 상품 금액 합계 → 등급 할인 → 쿠폰 → 배송비 → 일요일 할인 → 포인트 사용
 * 포인트 적립 대상 금액은 결제 금액에서 배송비를 뺀 금액이다. 포인트로 결제한 금액은 들어가지 않는다. 적립률은 포인트 컨텍스트가 정한다.
 */
public class Order {

    private final Grade grade;
    private final OrderLines lines;
    private final CouponPolicy coupon;
    private final PointUsage pointUsage;

    /** 포인트를 사용하지 않는 주문. */
    public Order(Grade grade, OrderLines lines, CouponPolicy coupon) {
        this(grade, lines, coupon, PointUsage.NONE);
    }

    /** 등급이 쓸 수 없는 쿠폰이면 주문을 만들 수 없다. 예: VIP 회원 + 무료 배송 쿠폰 */
    public Order(Grade grade, OrderLines lines, CouponPolicy coupon, PointUsage pointUsage) {
        coupon.checkUsableBy(grade);
        this.grade = grade;
        this.lines = lines;
        this.coupon = coupon;
        this.pointUsage = pointUsage;
    }

    public Money payment(LocalDate orderDate) {
        return amount(orderDate).payment();
    }

    /** 포인트 적립 대상 금액: 결제 금액에서 배송비를 뺀 금액. 포인트로 결제한 금액은 들어가지 않는다. */
    public Money pointEarnableAmount(LocalDate orderDate) {
        return amount(orderDate).pointEarnableAmount();
    }

    private OrderAmount amount(LocalDate orderDate) {
        OrderAmount discounted = new OrderAmount(lines.productTotal()).discountBy(grade);
        return coupon.applyTo(discounted, grade)
                .withShippingFee(grade)
                .withSundayDiscount(orderDate)
                .usePoint(pointUsage);
    }
}
