package nextstep.order.domain;

import nextstep.common.domain.Money;
import nextstep.coupon.domain.FixedRateCouponPolicy;
import nextstep.coupon.domain.FreeShippingCouponPolicy;
import nextstep.coupon.domain.NoEffectCouponPolicy;
import nextstep.member.domain.Grade;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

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
}
