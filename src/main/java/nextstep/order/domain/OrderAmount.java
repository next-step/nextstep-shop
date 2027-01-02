package nextstep.order.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;
import nextstep.point.domain.PointUsage;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Objects;

/**
 * 주문 금액. 할인 전 상품 금액 합계와, 할인·배송비를 반영해 가는 결제 금액, 배송 상태를 함께 들고 다닌다.
 * 불변이며, 할인이나 배송비를 반영하면 새 주문 금액을 돌려준다.
 */
public final class OrderAmount {

    private static final Money FREE_SHIPPING_THRESHOLD = new Money(50_000);
    private static final Money SUNDAY_DISCOUNT = new Money(1_000);

    private final Money productTotal;
    private final Money payment;
    private final Shipping shipping;

    /** 할인 전 상품 금액 합계로 시작하는 주문 금액. 결제 금액은 상품 금액 합계와 같다. */
    public OrderAmount(Money productTotal) {
        this(productTotal, productTotal, Shipping.UNDECIDED);
    }

    /** 배송 상태를 아직 정하지 않은 주문 금액. */
    public OrderAmount(int productTotal, int payment) {
        this(productTotal, payment, Shipping.UNDECIDED);
    }

    public OrderAmount(int productTotal, int payment, Shipping shipping) {
        this(new Money(productTotal), new Money(payment), shipping);
    }

    public OrderAmount(Money productTotal, Money payment, Shipping shipping) {
        this.productTotal = productTotal;
        this.payment = payment;
        this.shipping = shipping;
    }

    public OrderAmount discountBy(Grade grade) {
        return withPayment(grade.discount(payment));
    }

    /** 할인 금액을 뺀다. 할인 금액이 결제 금액보다 크면 결제 금액까지만 빼서 0원이 된다. */
    public OrderAmount discount(Money discount) {
        return withPayment(payment.minus(discount.min(payment)));
    }

    /** 결제 금액의 퍼센트만큼 뺀다. 할인액의 원 미만은 버리고, 결제 금액까지만 뺀다. */
    public OrderAmount percentOff(int percent) {
        return discount(payment.percent(percent));
    }

    /** 결제 금액의 퍼센트만큼 빼되, 할인액은 할인 한도를 넘지 않는다. 할인액의 원 미만은 버린다. */
    public OrderAmount percentOff(int percent, Money limit) {
        return discount(payment.percent(percent).min(limit));
    }

    /** 배송비를 붙이지 않게 한다. 금액은 그대로다. 배송비를 이미 붙였다면 무료 배송으로 바꿀 수 없다. */
    public OrderAmount freeShipping() {
        return new OrderAmount(productTotal, payment, shipping.exempt());
    }

    public boolean isProductTotalLessThan(Money money) {
        return productTotal.isLessThan(money);
    }

    /**
     * 결제 금액이 50,000원 미만이면 배송비 3,000원을 붙인다. 등급이나 쿠폰으로 면제되면 붙이지 않는다.
     * 배송 상태가 이미 정해졌으면(무료 배송이거나 배송비를 붙였으면) 그대로 둔다.
     */
    public OrderAmount withShippingFee(Grade grade) {
        if (!shipping.isUndecided() || grade.isShippingFree() || !payment.isLessThan(FREE_SHIPPING_THRESHOLD)) {
            return this;
        }
        return new OrderAmount(productTotal, payment.plus(Shipping.CHARGED.fee()), Shipping.CHARGED);
    }

    /** 일요일이면 1,000원을 뺀다. 결제 금액이 0원보다 작아지지는 않는다. */
    public OrderAmount withSundayDiscount(LocalDate date) {
        if (date.getDayOfWeek() != DayOfWeek.SUNDAY) {
            return this;
        }
        return discount(SUNDAY_DISCOUNT);
    }

    /** 포인트로 결제한 금액만큼 뺀다. 결제 금액보다 많은 포인트는 사용할 수 없다. */
    public OrderAmount usePoint(PointUsage usage) {
        Money pointAmount = usage.toMoney();
        if (payment.isLessThan(pointAmount)) {
            throw new BusinessRuleException("결제 금액보다 많은 포인트를 사용할 수 없습니다.");
        }
        return withPayment(payment.minus(pointAmount));
    }

    public Money payment() {
        return payment;
    }

    /** 포인트 적립 대상 금액. 결제 금액에서 붙인 배송비를 뺀 금액이며, 0원보다 작아지지 않는다. */
    public Money pointEarnableAmount() {
        return payment.minus(shipping.fee().min(payment));
    }

    private OrderAmount withPayment(Money payment) {
        return new OrderAmount(productTotal, payment, shipping);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderAmount that)) return false;
        return productTotal.equals(that.productTotal)
                && payment.equals(that.payment)
                && shipping == that.shipping;
    }

    @Override
    public int hashCode() {
        return Objects.hash(productTotal, payment, shipping);
    }

    @Override
    public String toString() {
        return "OrderAmount{productTotal=" + productTotal + ", payment=" + payment + ", shipping=" + shipping + "}";
    }
}
