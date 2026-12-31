package nextstep.coupon.application;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.NotFoundException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.FixedAmountCouponPolicy;
import nextstep.coupon.domain.NoEffectCouponPolicy;
import nextstep.fake.FakeCouponRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponServiceTest {

    private final FakeCouponRepository couponRepository = new FakeCouponRepository();
    private final CouponService couponService = new CouponService(couponRepository);

    @Test
    void 쿠폰_코드의_적용_규칙을_찾는다() {
        couponRepository.save(new Coupon("WELCOME", 1, 3_000, 0, 0));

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

    @Test
    void 쿠폰을_등록하면_코드를_돌려준다() {
        assertThat(couponService.register("WELCOME", 1, 3_000, 0, 0)).isEqualTo("WELCOME");
    }

    @Test
    void 이미_있는_코드로_등록하면_거절한다() {
        couponService.register("WELCOME", 1, 3_000, 0, 0);

        assertThatThrownBy(() -> couponService.register("WELCOME", 2, 0, 10, 0))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("이미 있는 쿠폰 코드입니다: WELCOME");
    }

    @Test
    void 같은_코드를_동시에_등록해서_DB_제약에_걸리면_이미_있는_코드로_거절한다() {
        FakeCouponRepository racingRepository = new FakeCouponRepository() {
            @Override
            public <S extends Coupon> S saveAndFlush(S entity) {
                throw new DataIntegrityViolationException("UNIQUE 제약 위반");
            }
        };
        CouponService service = new CouponService(racingRepository);

        assertThatThrownBy(() -> service.register("WELCOME", 1, 3_000, 0, 0))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("이미 있는 쿠폰 코드입니다: WELCOME");
    }

    @Test
    void 알_수_없는_종류로_등록하면_거절한다() {
        assertThatThrownBy(() -> couponService.register("ETC", 9, 0, 0, 0))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("알 수 없는 쿠폰 종류입니다: 9");
    }

    @Test
    void 없는_코드로_조회하면_찾을_수_없다() {
        assertThatThrownBy(() -> couponService.find("NONE"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("존재하지 않는 쿠폰입니다: NONE");
    }
}
