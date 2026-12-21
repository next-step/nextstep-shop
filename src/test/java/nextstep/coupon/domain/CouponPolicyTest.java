package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponPolicyTest {

    @Nested
    class 정액_할인 {

        @Test
        void 할인_금액만큼_뺀다() {
            CouponPolicy policy = new FixedAmountDiscount(3_000);

            assertThat(policy.apply(20_000, Grade.NORMAL).amount()).isEqualTo(17_000);
        }
    }

    @Nested
    class 정률_할인 {

        @Test
        void 할인율만큼_뺀다() {
            CouponPolicy policy = new RateDiscount(10);

            assertThat(policy.apply(20_000, Grade.NORMAL).amount()).isEqualTo(18_000);
        }
    }

    @Nested
    class 한도가_있는_정률_할인 {

        @Test
        void 할인율만큼_빼되_할인_금액은_한도를_넘지_않는다() {
            CouponPolicy policy = new CappedRateDiscount(20, 10_000);

            assertThat(policy.apply(30_000, Grade.NORMAL).amount()).isEqualTo(24_000);
            assertThat(policy.apply(60_000, Grade.NORMAL).amount()).isEqualTo(50_000);
        }
    }

    @Nested
    class 무료_배송 {

        @Test
        void 금액은_할인하지_않고_배송비를_면제한다() {
            CouponPolicy policy = new FreeShipping();

            OrderAmount orderAmount = policy.apply(20_000, Grade.NORMAL);

            assertThat(orderAmount.amount()).isEqualTo(20_000);
            assertThat(orderAmount.addShippingFee(Grade.NORMAL).amount()).isEqualTo(20_000);
        }

        @Test
        void 할인_전_상품_금액이_10000원_미만이면_배송비를_면제하지_않는다() {
            CouponPolicy policy = new FreeShipping();

            OrderAmount orderAmount = policy.apply(9_999, Grade.NORMAL);

            assertThat(orderAmount.addShippingFee(Grade.NORMAL).amount()).isEqualTo(12_999);
        }

        @Test
        void VIP_회원이_쓰면_금액과_관계없이_거절한다() {
            CouponPolicy policy = new FreeShipping();

            assertThatThrownBy(() -> policy.apply(9_000, Grade.VIP))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }
    }

    @Nested
    class 할인_없음 {

        @Test
        void 금액을_그대로_둔다() {
            CouponPolicy policy = new NoDiscount();

            assertThat(policy.apply(20_000, Grade.NORMAL).amount()).isEqualTo(20_000);
        }
    }
}
