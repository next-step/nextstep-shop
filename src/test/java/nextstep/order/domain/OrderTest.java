package nextstep.order.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import nextstep.coupon.domain.FixedAmountDiscount;
import nextstep.coupon.domain.FreeShipping;
import nextstep.coupon.domain.NoDiscount;
import nextstep.member.domain.Grade;
import nextstep.point.domain.PointUsage;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 12, 16);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 12, 20);
    private static final CouponPolicy NO_COUPON = new NoDiscount();

    private static OrderLines 상품_한개(int price) {
        return new OrderLines(List.of(new OrderLine(price, 1)));
    }

    @Test
    void 등급_할인_후_금액이_배송비_기준이_된다() {
        Order order = new Order(Grade.GOLD, 상품_한개(52_000), NO_COUPON);

        // 52,000 × 0.95 = 49,400 + 배송비 3,000
        assertThat(order.payment(WEDNESDAY)).isEqualTo(new Money(52_400));
    }

    @Test
    void 쿠폰은_등급_할인_후_금액에_적용된다() {
        Order order = new Order(Grade.GOLD, 상품_한개(60_000), new FixedAmountDiscount(new Money(6_000)));

        // 60,000 × 0.95 = 57,000 - 6,000 = 51,000
        assertThat(order.payment(WEDNESDAY)).isEqualTo(new Money(51_000));
    }

    @Test
    void 무료_배송_쿠폰을_쓰면_배송비가_붙지_않는다() {
        Order order = new Order(Grade.NORMAL, 상품_한개(20_000), new FreeShipping());

        assertThat(order.payment(WEDNESDAY)).isEqualTo(new Money(20_000));
    }

    @Test
    void 배송비가_면제되는_등급과_무료_배송_쿠폰으로는_주문을_만들_수_없다() {
        assertThatThrownBy(() -> new Order(Grade.VIP, 상품_한개(20_000), new FreeShipping()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
    }

    @Test
    void 일요일_할인은_배송비를_더한_뒤_적용된다() {
        Order order = new Order(Grade.NORMAL, 상품_한개(20_000), NO_COUPON);

        // 20,000 + 3,000 - 1,000
        assertThat(order.payment(SUNDAY)).isEqualTo(new Money(22_000));
    }

    @Test
    void 포인트는_일요일_할인까지_반영한_뒤_마지막에_사용한다() {
        Order order = new Order(Grade.NORMAL, 상품_한개(20_000), NO_COUPON, new PointUsage(2_000));

        // 20,000 + 3,000 - 1,000 = 22,000 - 2,000
        assertThat(order.payment(SUNDAY)).isEqualTo(new Money(20_000));
    }

    @Test
    void 적립_대상_금액은_결제_금액에서_배송비를_뺀_금액이다() {
        Order order = new Order(Grade.NORMAL, 상품_한개(30_000), NO_COUPON);

        // 결제 금액 30,000 + 배송비 3,000 = 33,000 → 33,000 - 3,000
        assertThat(order.pointEarnableAmount(WEDNESDAY)).isEqualTo(new Money(30_000));
    }

    @Test
    void 적립_대상_금액은_할인을_모두_반영한_결제_금액이다() {
        Order order = new Order(Grade.GOLD, 상품_한개(60_000), new FixedAmountDiscount(new Money(6_000)));

        // 60,000 × 0.95 = 57,000 - 6,000 = 51,000 (배송비 없음)
        assertThat(order.pointEarnableAmount(WEDNESDAY)).isEqualTo(new Money(51_000));
    }

    @Test
    void 적립_대상_금액은_일요일_할인을_반영한다() {
        Order order = new Order(Grade.NORMAL, 상품_한개(20_000), NO_COUPON);

        // 20,000 + 3,000 - 1,000 = 22,000 → 22,000 - 3,000
        assertThat(order.pointEarnableAmount(SUNDAY)).isEqualTo(new Money(19_000));
    }

    @Test
    void 포인트로_결제한_금액은_적립_대상_금액에_들어가지_않는다() {
        Order order = new Order(Grade.GOLD, 상품_한개(60_000), NO_COUPON, new PointUsage(5_000));

        // 60,000 × 0.95 = 57,000 - 5,000 = 52,000
        assertThat(order.pointEarnableAmount(WEDNESDAY)).isEqualTo(new Money(52_000));
    }
}
