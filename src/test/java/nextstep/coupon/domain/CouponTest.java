package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** 쿠폰 등록 규칙 */
class CouponTest {

    @Test
    void 알_수_없는_종류면_만들_수_없다() {
        assertThatThrownBy(() -> new Coupon("ETC", 9, 0, 0, 0))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("알 수 없는 쿠폰 종류입니다: 9");
    }

    @Test
    void 쿠폰_코드가_없거나_비어_있으면_만들_수_없다() {
        assertThatThrownBy(() -> new Coupon(null, 1, 1_000, 0, 0))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("쿠폰 코드는 비어 있을 수 없습니다.");
        assertThatThrownBy(() -> new Coupon(" ", 1, 1_000, 0, 0))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("쿠폰 코드는 비어 있을 수 없습니다.");
    }

    @Test
    void 할인_금액이_음수이면_만들_수_없다() {
        assertThatThrownBy(() -> new Coupon("MINUS", 1, -1, 0, 0))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("쿠폰 할인 금액은 0원 이상이어야 합니다.");
    }

    @Test
    void 할인율이_음수이면_만들_수_없다() {
        assertThatThrownBy(() -> new Coupon("MINUS", 2, 0, -10, 0))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("쿠폰 할인율은 0% 이상이어야 합니다.");
    }

    @Test
    void 할인_한도가_음수이면_만들_수_없다() {
        assertThatThrownBy(() -> new Coupon("MINUS", 4, 0, 10, -5_000))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("쿠폰 할인 한도는 0원 이상이어야 합니다.");
    }

    @Test
    void 한도_정률_쿠폰은_할인_한도가_0원이면_만들_수_없다() {
        assertThatThrownBy(() -> new Coupon("NO-MAX", 4, 0, 10, 0))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("할인 한도가 있는 정률 쿠폰은 할인 한도가 1원 이상이어야 합니다.");
    }

    @Test
    void 한도_정률_쿠폰은_할인_한도가_1원_이상이면_만들_수_있다() {
        Coupon coupon = new Coupon(new CouponCode("MAX1"), CouponType.LIMITED_RATE,
                new CouponAmount(0), new DiscountRate(10), new DiscountLimit(1));

        assertThat(coupon.getCode()).isEqualTo("MAX1");
        assertThat(coupon.getType()).isEqualTo(4);
        assertThat(coupon.getAmount()).isZero();
        assertThat(coupon.getRate()).isEqualTo(10);
        assertThat(coupon.getMaxDiscount()).isEqualTo(1);
    }

    @Test
    void 한도_정률이_아닌_쿠폰은_할인_한도가_0원이어도_만들_수_있다() {
        assertThatCode(() -> new Coupon("RATE", 2, 0, 10, 0)).doesNotThrowAnyException();
    }

    @Test
    void 할인율이_100퍼센트면_만들_수_있다() {
        assertThatCode(() -> new Coupon("RATE100", 2, 0, 100, 0)).doesNotThrowAnyException();
    }

    @Test
    void 할인율이_100퍼센트를_넘으면_거절한다() {
        assertThatThrownBy(() -> new Coupon("RATE101", 2, 0, 101, 0))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("쿠폰 할인율은 100% 이하여야 합니다.");
    }
}
