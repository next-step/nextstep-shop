package nextstep.coupon.application;

import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.FixedAmountCouponPolicy;
import nextstep.coupon.domain.NoEffectCouponPolicy;
import nextstep.fake.FakeCouponRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponServiceTest {

    private final FakeCouponRepository couponRepository = new FakeCouponRepository();
    private final CouponService couponService = new CouponService(couponRepository);

    @Test
    void 쿠폰_코드의_적용_규칙을_찾는다() {
        couponRepository.save(new Coupon("WELCOME", 1, 3_000, 0));

        assertThat(couponService.findPolicy("WELCOME")).isEqualTo(new FixedAmountCouponPolicy(3_000));
    }

    @Test
    void 쿠폰_코드가_없으면_할인하지_않는_규칙을_돌려준다() {
        assertThat(couponService.findPolicy(null)).isEqualTo(new NoEffectCouponPolicy());
    }

    @Test
    void 없는_쿠폰_코드면_거절한다() {
        assertThatThrownBy(() -> couponService.findPolicy("NONE"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("존재하지 않는 쿠폰입니다: NONE");
    }
}
