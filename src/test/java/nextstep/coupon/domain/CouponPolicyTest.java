package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponPolicyTest {

    @Test
    void 정액_쿠폰은_할인_금액만큼_할인한다() {
        CouponDiscount result = new Coupon("WELCOME", 1, 3_000, 0).policy()
                .discount(new CouponContext(new Money(57_000), new Money(60_000), false));

        assertThat(result).isEqualTo(new CouponDiscount(new Money(3_000), false));
    }

    @Test
    void 정률_쿠폰은_등급_할인_후_금액에서_할인율만큼_할인하고_소수점은_버린다() {
        CouponDiscount result = new Coupon("TEN", 2, 0, 10).policy()
                .discount(new CouponContext(new Money(1_005), new Money(1_005), false));

        // 1,005 × 10% = 100.5 → 100
        assertThat(result).isEqualTo(new CouponDiscount(new Money(100)));
    }

    @Test
    void 정률_쿠폰은_큰_금액에서도_할인율만큼_할인한다() {
        CouponDiscount result = new Coupon("TEN", 2, 0, 10).policy()
                .discount(new CouponContext(new Money(300_000_000), new Money(300_000_000), false));

        assertThat(result).isEqualTo(new CouponDiscount(new Money(30_000_000)));
    }

    @Test
    void 규칙이_생기기_전에_저장된_100퍼센트_초과_정률_쿠폰은_금액보다_큰_할인을_돌려준다() {
        CouponDiscount result = CouponType.from(2).policyOf(0, 150, 0)
                .discount(new CouponContext(new Money(10_000), new Money(10_000), false));

        assertThat(result).isEqualTo(new CouponDiscount(new Money(15_000)));
    }

    @Test
    void 무료_배송_쿠폰은_할인_전_금액이_1만원_이상이면_배송비를_면제하고_금액은_할인하지_않는다() {
        CouponDiscount result = new Coupon("FREESHIP", 3, 0, 0).policy()
                .discount(new CouponContext(new Money(10_000), new Money(10_000), false));

        assertThat(result).isEqualTo(new CouponDiscount(new Money(0), true));
    }

    @Test
    void 무료_배송_쿠폰은_등급_할인_후_1만원_미만이어도_원금이_1만원_이상이면_배송비를_면제한다() {
        CouponDiscount result = new Coupon("FREESHIP", 3, 0, 0).policy()
                .discount(new CouponContext(new Money(9_500), new Money(10_000), false));

        assertThat(result).isEqualTo(new CouponDiscount(new Money(0), true));
    }

    @Test
    void 무료_배송_쿠폰은_할인_전_금액이_1만원_미만이면_면제하지_않는다() {
        CouponDiscount result = new Coupon("FREESHIP", 3, 0, 0).policy()
                .discount(new CouponContext(new Money(9_999), new Money(9_999), false));

        assertThat(result).isEqualTo(new CouponDiscount(new Money(0), false));
    }

    @Test
    void VIP_회원은_무료_배송_쿠폰을_쓸_수_없다() {
        CouponPolicy policy = new Coupon("FREESHIP", 3, 0, 0).policy();

        assertThatThrownBy(() -> policy.discount(new CouponContext(new Money(10_000), new Money(10_000), true)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
    }

    @Test
    void 이미_저장된_알_수_없는_종류의_쿠폰은_할인하지_않는다() {
        CouponDiscount result = 저장된_쿠폰(new Coupon("ETC", 1, 0, 0), 9).policy()
                .discount(new CouponContext(new Money(10_000), new Money(10_000), false));

        assertThat(result).isEqualTo(new CouponDiscount(new Money(0), false));
    }

    /** 등록 규칙이 생기기 전에 저장된 쿠폰을 흉내 낸다. JPA는 생성자를 거치지 않고 읽는다. */
    private Coupon 저장된_쿠폰(Coupon coupon, int type) {
        ReflectionTestUtils.setField(coupon, "type", type);
        return coupon;
    }
}
