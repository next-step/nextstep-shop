package nextstep.coupon.domain;

import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LimitedRateCouponPolicyTest {

    private final CouponPolicy policy = new LimitedRateCouponPolicy(20, 10_000);

    @Test
    void 할인_금액이_한도보다_작으면_할인율만큼_할인한다() {
        assertThat(policy.discount(new CouponContext(new Money(30_000), new Money(30_000), false)))
                .isEqualTo(new CouponDiscount(new Money(6_000)));
    }

    @Test
    void 할인_금액이_한도와_같으면_한도만큼_할인한다() {
        assertThat(policy.discount(new CouponContext(new Money(50_000), new Money(50_000), false)))
                .isEqualTo(new CouponDiscount(new Money(10_000)));
    }

    @Test
    void 할인_금액이_한도를_넘으면_한도까지만_할인한다() {
        // 57,000 × 20% = 11,400 → 한도 10,000
        assertThat(policy.discount(new CouponContext(new Money(57_000), new Money(60_000), false)))
                .isEqualTo(new CouponDiscount(new Money(10_000)));
    }

    @Test
    void 큰_금액도_한도만큼_할인한다() {
        assertThat(policy.discount(new CouponContext(new Money(300_000_000), new Money(300_000_000), false)))
                .isEqualTo(new CouponDiscount(new Money(10_000)));
    }

    @Test
    void 할인_금액의_원_단위_미만은_버린다() {
        // 1,999 × 15% = 299.85 → 299
        assertThat(new LimitedRateCouponPolicy(15, 10_000).discount(new CouponContext(new Money(1_999), new Money(1_999), false)))
                .isEqualTo(new CouponDiscount(new Money(299)));
    }

    @Test
    void 쿠폰_종류_4는_한도_정률_쿠폰이다() {
        CouponPolicy created = new Coupon("LIMITED", 4, 0, 20, 10_000).policy();

        assertThat(created).isEqualTo(new LimitedRateCouponPolicy(20, 10_000));
    }

    @Test
    void 기존_정률_쿠폰은_한도_없이_할인한다() {
        CouponDiscount result = new Coupon("RATE", 2, 0, 20, 0).policy()
                .discount(new CouponContext(new Money(100_000), new Money(100_000), false));

        assertThat(result).isEqualTo(new CouponDiscount(new Money(20_000)));
    }
}
