package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;
import nextstep.order.domain.Shipping;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponTest {

    @Nested
    class 정액_쿠폰 {

        @Test
        void 결제_금액에서_쿠폰_금액을_뺀다() {
            Coupon coupon = aCoupon().fixedAmount(6_000).build();
            OrderAmount amount = new OrderAmount(20_000, 20_000);

            assertThat(coupon.applyTo(amount, Grade.NORMAL)).isEqualTo(new OrderAmount(20_000, 14_000));
        }
    }

    @Nested
    class 정률_쿠폰 {

        @Test
        void 결제_금액에서_할인율만큼_빼고_원_미만은_버린다() {
            Coupon coupon = aCoupon().rate(10).build();
            OrderAmount amount = new OrderAmount(12_345, 12_345);

            assertThat(coupon.applyTo(amount, Grade.NORMAL)).isEqualTo(new OrderAmount(12_345, 11_111));
        }
    }

    @Nested
    class 할인_한도가_있는_정률_쿠폰 {

        @Test
        void 할인율만큼_빼되_할인_한도까지만_뺀다() {
            Coupon coupon = aCoupon().rate(20, 10_000).build();
            OrderAmount amount = new OrderAmount(60_000, 57_000);

            // 57,000 × 20% = 11,400 → 한도 10,000
            assertThat(coupon.applyTo(amount, Grade.GOLD)).isEqualTo(new OrderAmount(60_000, 47_000));
        }
    }

    @Nested
    class 무료_배송_쿠폰 {

        private final Coupon coupon = aCoupon().freeShipping().build();

        @Test
        void 상품_금액_합계가_10000원_이상이면_금액은_그대로_두고_무료_배송으로_만든다() {
            OrderAmount amount = new OrderAmount(10_000, 9_500);

            assertThat(coupon.applyTo(amount, Grade.GOLD)).isEqualTo(new OrderAmount(10_000, 9_500, Shipping.FREE));
        }

        @Test
        void 상품_금액_합계가_10000원_미만이면_적용하지_않는다() {
            OrderAmount amount = new OrderAmount(9_999, 9_999);

            assertThat(coupon.applyTo(amount, Grade.NORMAL)).isEqualTo(amount);
        }

        @Test
        void 배송비가_면제되는_등급은_쓸_수_있는지_검사하면_거절된다() {
            assertThatThrownBy(() -> coupon.checkUsableBy(Grade.VIP))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }

        @Test
        void 배송비가_면제되지_않는_등급은_쓸_수_있다() {
            assertThatCode(() -> coupon.checkUsableBy(Grade.NORMAL)).doesNotThrowAnyException();
        }
    }

    @Test
    void 무료_배송이_아닌_쿠폰은_모든_등급이_쓸_수_있다() {
        Coupon coupon = aCoupon().fixedAmount(6_000).build();

        assertThatCode(() -> coupon.checkUsableBy(Grade.VIP)).doesNotThrowAnyException();
    }

    @Test
    void 알_수_없는_종류의_쿠폰은_주문_금액에_영향을_주지_않는다() {
        Coupon coupon = new Coupon("UNKNOWN", 99, 5_000, 50);
        OrderAmount amount = new OrderAmount(20_000, 20_000);

        assertThat(coupon.applyTo(amount, Grade.NORMAL)).isEqualTo(amount);
    }
}
