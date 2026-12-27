package nextstep.order.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import nextstep.coupon.domain.CouponDiscount;
import nextstep.member.domain.Point;

/**
 * 주문 금액 계산 중간 결과. 불변 값 객체다.
 * originalTotal: 할인 전 상품 금액 합계, total: 현재까지 계산된 결제 금액,
 * freeShipping: 무료 배송 쿠폰으로 배송비가 면제됐는지 여부, shippingFee: 결제 금액에 더한 배송비
 */
public record OrderPricing(Money originalTotal, Money total, boolean freeShipping, Money shippingFee) {

    /** 배송비를 아직 더하지 않은 계산 결과. */
    public OrderPricing(Money originalTotal, Money total, boolean freeShipping) {
        this(originalTotal, total, freeShipping, Money.ZERO);
    }

    /** 현재 금액을 넘는 할인은 현재 금액까지만 적용한다. 결제 금액은 0원 미만이 되지 않는다. */
    public OrderPricing discount(Money amount) {
        return new OrderPricing(originalTotal, total.minus(amount.min(total)), freeShipping, shippingFee);
    }

    /** 쿠폰 할인 결과를 적용한다. 할인 금액은 현재 금액까지만 적용하고, 배송비 면제를 표시한다. */
    public OrderPricing applyCoupon(CouponDiscount coupon) {
        OrderPricing discounted = discount(coupon.amount());
        if (coupon.freeShipping()) {
            return discounted.markFreeShipping();
        }
        return discounted;
    }

    public OrderPricing addFee(Money fee) {
        return new OrderPricing(originalTotal, total.plus(fee), freeShipping, shippingFee.plus(fee));
    }

    public OrderPricing markFreeShipping() {
        return new OrderPricing(originalTotal, total, true, shippingFee);
    }

    /** 사용 포인트만큼 결제 금액에서 뺀다. 결제 금액보다 많이 사용하면 BusinessRuleException을 던진다. */
    public OrderPricing usePoint(Point point) {
        Money amount = point.toMoney();
        if (total.isLessThan(amount)) {
            throw new BusinessRuleException("결제 금액보다 많은 포인트를 사용할 수 없습니다.");
        }
        return new OrderPricing(originalTotal, total.minus(amount), freeShipping, shippingFee);
    }

    /** 포인트 적립 대상 금액. 결제 금액에서 배송비를 뺀 금액이고, 0원 미만이 되지 않는다. */
    public Money earnableTotal() {
        return total.minus(shippingFee.min(total));
    }
}
