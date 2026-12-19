package nextstep.order.domain;

import nextstep.member.domain.Grade;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** 계산 중인 주문 금액. 할인 전 상품 금액, 지금 금액, 무료 배송 여부를 가진다. */
public class OrderAmount {

    private static final int SHIPPING_FEE = 3_000;
    private static final int MINIMUM_AMOUNT_WITHOUT_SHIPPING_FEE = 50_000;
    private static final int SUNDAY_DISCOUNT = 1_000;
    private static final int PERCENT = 100;

    private final int productTotal;
    private final int amount;
    private final boolean freeShipping;

    public OrderAmount(int productTotal) {
        this(productTotal, productTotal, false);
    }

    private OrderAmount(int productTotal, int amount, boolean freeShipping) {
        this.productTotal = productTotal;
        this.amount = amount;
        this.freeShipping = freeShipping;
    }

    public OrderAmount discountByGrade(Grade grade) {
        return new OrderAmount(productTotal, grade.discount(amount), freeShipping);
    }

    public OrderAmount minus(int discount) {
        return new OrderAmount(productTotal, amount - discount, freeShipping);
    }

    /** 할인 금액(금액 × 할인율 / 100)의 원 미만은 정수 나눗셈으로 버린다. */
    public OrderAmount discountByRate(int rate) {
        return minus(amount * rate / PERCENT);
    }

    /** 할인 전 상품 금액이 기준 이상이면 무료 배송이다. */
    public OrderAmount freeShippingFrom(int minimumProductTotal) {
        return new OrderAmount(productTotal, amount, productTotal >= minimumProductTotal);
    }

    public OrderAmount addShippingFee(Grade grade) {
        if (freeShipping || grade.isShippingFree() || amount >= MINIMUM_AMOUNT_WITHOUT_SHIPPING_FEE) {
            return this;
        }
        return new OrderAmount(productTotal, amount + SHIPPING_FEE, freeShipping);
    }

    public OrderAmount discountOnSunday(LocalDate date) {
        if (date.getDayOfWeek() != DayOfWeek.SUNDAY) {
            return this;
        }
        return minus(SUNDAY_DISCOUNT);
    }

    public int amount() {
        return amount;
    }
}
