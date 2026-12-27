package nextstep.order.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import nextstep.coupon.domain.CouponDiscount;
import nextstep.member.domain.Point;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderPricingTest {

    @Test
    void 할인은_금액을_뺀다() {
        assertThat(new OrderPricing(new Money(10_000), new Money(10_000), false).discount(new Money(3_000)).total()).isEqualTo(new Money(7_000));
    }

    @Test
    void 할인이_금액과_같으면_0원이_된다() {
        assertThat(new OrderPricing(new Money(10_000), new Money(10_000), false).discount(new Money(10_000)).total()).isEqualTo(Money.ZERO);
    }

    @Test
    void 할인이_금액보다_크면_0원까지만_할인한다() {
        assertThat(new OrderPricing(new Money(10_000), new Money(9_000), false).discount(new Money(20_000)).total()).isEqualTo(Money.ZERO);
    }

    @Test
    void 쿠폰_할인_금액을_뺀다() {
        OrderPricing result = new OrderPricing(new Money(60_000), new Money(57_000), false).applyCoupon(new CouponDiscount(new Money(3_000)));

        assertThat(result).isEqualTo(new OrderPricing(new Money(60_000), new Money(54_000), false));
    }

    @Test
    void 쿠폰_할인이_금액보다_크면_0원까지만_할인한다() {
        OrderPricing result = new OrderPricing(new Money(10_000), new Money(10_000), false).applyCoupon(new CouponDiscount(new Money(15_000)));

        assertThat(result.total()).isEqualTo(Money.ZERO);
    }

    @Test
    void 쿠폰_할인이_int_최댓값이어도_0원까지만_할인한다() {
        OrderPricing result = new OrderPricing(new Money(2_000_000_000), new Money(2_000_000_000), false)
                .applyCoupon(new CouponDiscount(new Money(Integer.MAX_VALUE)));

        assertThat(result.total()).isEqualTo(Money.ZERO);
    }

    @Test
    void 쿠폰이_배송비를_면제하면_무료_배송으로_표시한다() {
        OrderPricing result = new OrderPricing(new Money(10_000), new Money(9_500), false).applyCoupon(new CouponDiscount(new Money(0), true));

        assertThat(result).isEqualTo(new OrderPricing(new Money(10_000), new Money(9_500), true));
    }

    @Test
    void 배송비를_더하면_더한_배송비를_기록한다() {
        OrderPricing result = new OrderPricing(new Money(30_000), new Money(30_000), false).addFee(new Money(3_000));

        assertThat(result).isEqualTo(new OrderPricing(new Money(30_000), new Money(33_000), false, new Money(3_000)));
    }

    @Test
    void 포인트를_사용하면_결제_금액에서_뺀다() {
        OrderPricing pricing = new OrderPricing(new Money(60_000), new Money(57_000), false);

        assertThat(pricing.usePoint(new Point(5_000)).total()).isEqualTo(new Money(52_000));
    }

    @Test
    void 결제_금액과_같은_포인트를_사용하면_0원이_된다() {
        OrderPricing pricing = new OrderPricing(new Money(1_000), new Money(4_000), false, new Money(3_000));

        assertThat(pricing.usePoint(new Point(4_000)).total()).isEqualTo(Money.ZERO);
    }

    @Test
    void 결제_금액보다_많은_포인트를_사용하면_거절한다() {
        OrderPricing pricing = new OrderPricing(new Money(1_000), new Money(4_000), false, new Money(3_000));

        assertThatThrownBy(() -> pricing.usePoint(new Point(4_100)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("결제 금액보다 많은 포인트를 사용할 수 없습니다.");
    }

    @Test
    void 적립_대상_금액은_결제_금액에서_배송비를_뺀_금액이다() {
        OrderPricing pricing = new OrderPricing(new Money(30_000), new Money(33_000), false, new Money(3_000));

        assertThat(pricing.earnableTotal()).isEqualTo(new Money(30_000));
    }

    @Test
    void 결제_금액이_배송비보다_작으면_적립_대상_금액은_0원이다() {
        // 쿠폰으로 0원 + 배송비 3,000 - 일요일 할인 1,000 = 2,000
        OrderPricing pricing = new OrderPricing(new Money(10_000), new Money(2_000), false, new Money(3_000));

        assertThat(pricing.earnableTotal()).isEqualTo(Money.ZERO);
    }
}
