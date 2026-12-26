package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.member.domain.Grade;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponPolicyTest {

    private final CouponPolicyFactory factory = new CouponPolicyFactory();

    @Test
    void 정액_쿠폰은_할인_금액만큼_할인한다() {
        CouponDiscount result = factory.create(new Coupon("WELCOME", 1, 3_000, 0)).discount(new Money(57_000), new Money(60_000), Grade.GOLD);

        assertThat(result).isEqualTo(new CouponDiscount(new Money(3_000), false));
    }

    @Test
    void 정률_쿠폰은_등급_할인_후_금액에서_할인율만큼_할인하고_소수점은_버린다() {
        CouponDiscount result = factory.create(new Coupon("TEN", 2, 0, 10)).discount(new Money(1_005), new Money(1_005), Grade.NORMAL);

        // 1,005 × 10% = 100.5 → 100
        assertThat(result).isEqualTo(new CouponDiscount(new Money(100)));
    }

    @Test
    void 정률_쿠폰은_큰_금액에서도_할인율만큼_할인한다() {
        CouponDiscount result = factory.create(new Coupon("TEN", 2, 0, 10)).discount(new Money(300_000_000), new Money(300_000_000), Grade.NORMAL);

        assertThat(result).isEqualTo(new CouponDiscount(new Money(30_000_000)));
    }

    @Test
    void 할인율이_100퍼센트를_넘는_정률_쿠폰은_금액보다_큰_할인을_돌려준다() {
        CouponDiscount result = factory.create(new Coupon("RATE150", 2, 0, 150)).discount(new Money(10_000), new Money(10_000), Grade.NORMAL);

        assertThat(result).isEqualTo(new CouponDiscount(new Money(15_000)));
    }

    @Test
    void 무료_배송_쿠폰은_할인_전_금액이_1만원_이상이면_배송비를_면제하고_금액은_할인하지_않는다() {
        CouponDiscount result = factory.create(new Coupon("FREESHIP", 3, 0, 0)).discount(new Money(10_000), new Money(10_000), Grade.NORMAL);

        assertThat(result).isEqualTo(new CouponDiscount(new Money(0), true));
    }

    @Test
    void 무료_배송_쿠폰은_등급_할인_후_1만원_미만이어도_원금이_1만원_이상이면_배송비를_면제한다() {
        CouponDiscount result = factory.create(new Coupon("FREESHIP", 3, 0, 0)).discount(new Money(9_500), new Money(10_000), Grade.GOLD);

        assertThat(result).isEqualTo(new CouponDiscount(new Money(0), true));
    }

    @Test
    void 무료_배송_쿠폰은_할인_전_금액이_1만원_미만이면_면제하지_않는다() {
        CouponDiscount result = factory.create(new Coupon("FREESHIP", 3, 0, 0)).discount(new Money(9_999), new Money(9_999), Grade.NORMAL);

        assertThat(result).isEqualTo(new CouponDiscount(new Money(0), false));
    }

    @Test
    void VIP_회원은_무료_배송_쿠폰을_쓸_수_없다() {
        CouponPolicy policy = factory.create(new Coupon("FREESHIP", 3, 0, 0));

        assertThatThrownBy(() -> policy.discount(new Money(10_000), new Money(10_000), Grade.VIP))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
    }

    @Test
    void 알_수_없는_쿠폰_종류는_할인하지_않는다() {
        CouponDiscount result = factory.create(new Coupon("ETC", 9, 0, 0)).discount(new Money(10_000), new Money(10_000), Grade.NORMAL);

        assertThat(result).isEqualTo(new CouponDiscount(new Money(0), false));
    }

    @Test
    void 쿠폰이_없으면_NullPointerException이_난다() {
        assertThatThrownBy(() -> factory.create(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void 새_쿠폰_종류를_맵으로_등록해_확장할_수_있다() {
        CouponPolicyFactory custom = new CouponPolicyFactory(Map.of(
                99, coupon -> (discountedTotal, originalTotal, grade) -> new CouponDiscount(new Money(5_000))
        ));

        CouponDiscount result = custom.create(new Coupon("SPECIAL", 99, 0, 0)).discount(new Money(20_000), new Money(20_000), Grade.NORMAL);

        assertThat(result).isEqualTo(new CouponDiscount(new Money(5_000)));
    }
}
