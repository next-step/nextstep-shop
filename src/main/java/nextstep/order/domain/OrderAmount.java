package nextstep.order.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Point;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** 계산 중인 주문 금액. 할인 전 상품 금액, 지금 금액, 무료 배송 여부, 지금 금액에 붙은 배송비를 가진다. */
public class OrderAmount {

    private static final int SHIPPING_FEE = 3_000;
    private static final int MINIMUM_AMOUNT_WITHOUT_SHIPPING_FEE = 50_000;
    private static final int SUNDAY_DISCOUNT = 1_000;
    private static final int PERCENT = 100;

    private final int productTotal;
    private final int amount;
    private final boolean freeShipping;
    private final int shippingFee;

    public OrderAmount(int productTotal) {
        this(productTotal, productTotal, false, 0);
    }

    private OrderAmount(int productTotal, int amount, boolean freeShipping, int shippingFee) {
        this.productTotal = productTotal;
        this.amount = amount;
        this.freeShipping = freeShipping;
        this.shippingFee = shippingFee;
    }

    public OrderAmount discountByGrade(Grade grade) {
        return new OrderAmount(productTotal, grade.discount(amount), freeShipping, shippingFee);
    }

    /** 할인은 지금 금액까지만 적용한다. 쿠폰·일요일 할인 모두 금액을 0원보다 작게 만들지 않는다. */
    public OrderAmount minus(int discount) {
        return new OrderAmount(productTotal, amount - Math.min(discount, amount), freeShipping, shippingFee);
    }

    public OrderAmount discountByRate(int rate) {
        return minus(discountOf(rate));
    }

    /** 할인 금액이 한도를 넘으면 한도까지만 뺀다. */
    public OrderAmount discountByRate(int rate, int maxDiscount) {
        return minus(Math.min(discountOf(rate), maxDiscount));
    }

    /** 할인율로 계산한 할인 금액. 원 미만은 정수 나눗셈으로 버린다. */
    private int discountOf(int rate) {
        return amount * rate / PERCENT;
    }

    /** 할인 전 상품 금액이 기준 이상이면 무료 배송이다. */
    public OrderAmount freeShippingFrom(int minimumProductTotal) {
        return new OrderAmount(productTotal, amount, productTotal >= minimumProductTotal, shippingFee);
    }

    public OrderAmount addShippingFee(Grade grade) {
        if (freeShipping || grade.isShippingFree() || amount >= MINIMUM_AMOUNT_WITHOUT_SHIPPING_FEE) {
            return this;
        }
        return new OrderAmount(productTotal, amount + SHIPPING_FEE, freeShipping, SHIPPING_FEE);
    }

    public OrderAmount discountOnSunday(LocalDate date) {
        if (date.getDayOfWeek() != DayOfWeek.SUNDAY) {
            return this;
        }
        return minus(SUNDAY_DISCOUNT);
    }

    /** 포인트를 원으로 바꿔 뺀다. 배송비는 이미 정해졌으므로 다시 판단하지 않는다. */
    public OrderAmount usePoint(Point usedPoint) {
        int discount = usedPoint.toWon();
        if (discount > amount) {
            throw new BusinessRuleException("결제 금액보다 많은 포인트를 사용할 수 없습니다.");
        }
        return minus(discount);
    }

    /** 포인트 적립 대상 금액. 배송비는 적립 대상이 아니고, 0원보다 작아지지 않는다. */
    public int earningAmount() {
        return Math.max(amount - shippingFee, 0);
    }

    public int amount() {
        return amount;
    }
}
