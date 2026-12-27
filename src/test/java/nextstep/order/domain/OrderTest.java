package nextstep.order.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import nextstep.coupon.domain.FixedRateCouponPolicy;
import nextstep.coupon.domain.FreeShippingCouponPolicy;
import nextstep.coupon.domain.NoEffectCouponPolicy;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Point;
import nextstep.member.domain.PointUsage;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 14);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 12, 13);

    @Test
    void 일반_회원_평일_쿠폰_없음_주문_금액을_계산한다() {
        Order order = new Order(Grade.NORMAL, new Money(30_000), new NoEffectCouponPolicy());

        assertThat(order.calculateTotal(MONDAY)).isEqualTo(new Money(33_000));
    }

    @Test
    void VIP_회원_정률_쿠폰_일요일_할인이_순서대로_적용된다() {
        Order order = new Order(Grade.VIP, new Money(100_000), new FixedRateCouponPolicy(10));

        // 100_000 -> VIP 10% = 90_000 -> 정률 10% -9_000 = 81_000 -> VIP 무료배송 -> 일요일 -1_000 = 80_000
        assertThat(order.calculateTotal(SUNDAY)).isEqualTo(new Money(80_000));
    }

    @Test
    void 무료_배송_쿠폰이면_5만원_미만이어도_배송비가_없다() {
        Order order = new Order(Grade.NORMAL, new Money(20_000), new FreeShippingCouponPolicy());

        assertThat(order.calculateTotal(MONDAY)).isEqualTo(new Money(20_000));
    }

    // ---- 포인트 (docs/requirements/point.md 주문 예시) ----

    @Test
    void 포인트를_쓰지_않으면_배송비를_뺀_결제_금액의_1퍼센트를_적립한다() {
        Order order = new Order(Grade.NORMAL, new Money(30_000), new NoEffectCouponPolicy());

        assertThat(order.calculatePayment(MONDAY, PointUsage.NONE))
                .isEqualTo(new OrderPayment(new Money(33_000), Point.ZERO, new Point(300)));
    }

    @Test
    void 골드_회원은_포인트를_뺀_결제_금액의_2퍼센트를_적립한다() {
        Order order = new Order(Grade.GOLD, new Money(60_000), new NoEffectCouponPolicy());

        assertThat(order.calculatePayment(MONDAY, new PointUsage(5_000)))
                .isEqualTo(new OrderPayment(new Money(52_000), new Point(5_000), new Point(1_040)));
    }

    @Test
    void VIP_회원은_포인트를_뺀_결제_금액의_3퍼센트를_적립한다() {
        Order order = new Order(Grade.VIP, new Money(20_000), new NoEffectCouponPolicy());

        assertThat(order.calculatePayment(MONDAY, new PointUsage(3_000)))
                .isEqualTo(new OrderPayment(new Money(15_000), new Point(3_000), new Point(450)));
    }

    @Test
    void 포인트_사용은_일요일_할인_뒤에_적용한다() {
        Order order = new Order(Grade.NORMAL, new Money(30_000), new NoEffectCouponPolicy());

        // 30,000 + 배송비 3,000 - 일요일 1,000 = 32,000 - 2,000 = 30,000. 적립 (30,000 - 3,000) × 1% = 270
        assertThat(order.calculatePayment(SUNDAY, new PointUsage(2_000)))
                .isEqualTo(new OrderPayment(new Money(30_000), new Point(2_000), new Point(270)));
    }

    @Test
    void 배송비까지_포인트로_내면_적립하지_않는다() {
        Order order = new Order(Grade.NORMAL, new Money(1_000), new NoEffectCouponPolicy());

        assertThat(order.calculatePayment(MONDAY, new PointUsage(4_000)))
                .isEqualTo(new OrderPayment(Money.ZERO, new Point(4_000), Point.ZERO));
    }

    @Test
    void 결제_금액보다_많은_포인트를_사용하면_거절한다() {
        Order order = new Order(Grade.NORMAL, new Money(1_000), new NoEffectCouponPolicy());

        assertThatThrownBy(() -> order.calculatePayment(MONDAY, new PointUsage(4_100)))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("결제 금액보다 많은 포인트를 사용할 수 없습니다.");
    }
}
