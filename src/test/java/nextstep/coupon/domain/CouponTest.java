package nextstep.coupon.domain;

import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;
import org.junit.jupiter.api.Test;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;

class CouponTest {

    @Test
    void 정액_쿠폰은_정액_할인을_적용한다() {
        Coupon coupon = aCoupon().fixedAmount(3_000).build();

        assertThat(coupon.applyTo(20_000, Grade.NORMAL).amount()).isEqualTo(17_000);
    }

    @Test
    void 정률_쿠폰은_정률_할인을_적용한다() {
        Coupon coupon = aCoupon().rate(10).build();

        assertThat(coupon.applyTo(20_000, Grade.NORMAL).amount()).isEqualTo(18_000);
    }

    @Test
    void 무료_배송_쿠폰은_배송비를_면제한다() {
        Coupon coupon = aCoupon().freeShipping().build();

        OrderAmount orderAmount = coupon.applyTo(20_000, Grade.NORMAL);

        assertThat(orderAmount.addShippingFee(Grade.NORMAL).amount()).isEqualTo(20_000);
    }

    @Test
    void 한도가_있는_정률_쿠폰은_할인_금액을_한도까지만_적용한다() {
        Coupon coupon = aCoupon().cappedRate(20, 10_000).build();

        assertThat(coupon.applyTo(60_000, Grade.NORMAL).amount()).isEqualTo(50_000);
    }

    @Test
    void 처리하지_않는_종류의_쿠폰은_아무것도_하지_않는다() {
        Coupon coupon = aCoupon().unknownType(99).build();

        assertThat(coupon.applyTo(20_000, Grade.NORMAL).amount()).isEqualTo(20_000);
    }
}
