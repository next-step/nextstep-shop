package nextstep.coupon.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponTypeTest {

    @Test
    void 저장된_코드로_쿠폰_종류를_찾는다() {
        assertThat(CouponType.from(1)).isEqualTo(CouponType.FIXED_AMOUNT);
        assertThat(CouponType.from(2)).isEqualTo(CouponType.RATE);
        assertThat(CouponType.from(3)).isEqualTo(CouponType.FREE_SHIPPING);
    }

    @Test
    void 쿠폰_종류마다_저장되는_코드가_다르다() {
        assertThat(CouponType.FIXED_AMOUNT.getCode()).isEqualTo(1);
        assertThat(CouponType.RATE.getCode()).isEqualTo(2);
        assertThat(CouponType.FREE_SHIPPING.getCode()).isEqualTo(3);
    }

    @Test
    void 정액_쿠폰은_할인_금액만_가진다() {
        assertThatCode(() -> CouponType.FIXED_AMOUNT.validate(3_000, 0, 0)).doesNotThrowAnyException();
        assertThatThrownBy(() -> CouponType.FIXED_AMOUNT.validate(0, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CouponType.FIXED_AMOUNT.validate(3_000, 10, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 정률_쿠폰은_할인율만_가진다() {
        assertThatCode(() -> CouponType.RATE.validate(0, 10, 0)).doesNotThrowAnyException();
        assertThatThrownBy(() -> CouponType.RATE.validate(0, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CouponType.RATE.validate(3_000, 10, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CouponType.RATE.validate(0, 10, 5_000))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 할인율은_100퍼센트를_넘을_수_없다() {
        assertThatCode(() -> CouponType.RATE.validate(0, 100, 0)).doesNotThrowAnyException();
        assertThatThrownBy(() -> CouponType.RATE.validate(0, 101, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CouponType.RATE_WITH_LIMIT.validate(0, 150, 10_000))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 무료_배송_쿠폰은_아무_값도_가지지_않는다() {
        assertThatCode(() -> CouponType.FREE_SHIPPING.validate(0, 0, 0)).doesNotThrowAnyException();
        assertThatThrownBy(() -> CouponType.FREE_SHIPPING.validate(3_000, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 한도_정률_쿠폰은_할인율과_한도를_함께_가진다() {
        assertThatCode(() -> CouponType.RATE_WITH_LIMIT.validate(0, 20, 10_000)).doesNotThrowAnyException();
        assertThatThrownBy(() -> CouponType.RATE_WITH_LIMIT.validate(0, 20, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CouponType.RATE_WITH_LIMIT.validate(3_000, 20, 10_000))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 쿠폰은_종류에_맞지_않는_값으로_만들_수_없다() {
        assertThatThrownBy(() -> new Coupon("WELCOME", CouponType.FIXED_AMOUNT, 3_000, 50, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 모르는_코드는_거절한다() {
        assertThatThrownBy(() -> CouponType.from(99))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("알 수 없는 쿠폰 종류다: 99");
    }
}
