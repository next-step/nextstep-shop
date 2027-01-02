package nextstep.coupon.application;

import nextstep.coupon.domain.Coupon;
import nextstep.fake.FakeCouponRepository;
import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;
import org.junit.jupiter.api.Test;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;

class CouponServiceTest {

    private final FakeCouponRepository couponRepository = new FakeCouponRepository();
    private final CouponService couponService = new CouponService(couponRepository);

    @Test
    void 쿠폰_코드가_없으면_할인하지_않는_정책을_준다() {
        OrderAmount amount = new OrderAmount(20_000, 20_000);

        assertThat(couponService.policyOf(null).applyTo(amount, Grade.NORMAL)).isEqualTo(amount);
    }

    @Test
    void 등록된_쿠폰_코드면_그_쿠폰의_할인_정책을_준다() {
        Coupon coupon = couponRepository.save(aCoupon().code("FIX6000").fixedAmount(6_000).build());

        assertThat(couponService.policyOf("FIX6000")).isSameAs(coupon);
    }

    @Test
    void 등록되지_않은_쿠폰_코드면_null을_준다() {
        assertThat(couponService.policyOf("NONE")).isNull();
    }
}
