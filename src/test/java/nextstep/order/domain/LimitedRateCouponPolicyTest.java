package nextstep.order.domain;

import nextstep.coupon.domain.Coupon;
import nextstep.member.domain.Grade;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LimitedRateCouponPolicyTest {

    private final CouponPolicy policy = new LimitedRateCouponPolicy(20, 10_000);

    @Test
    void 할인_금액이_한도보다_작으면_할인율만큼_할인한다() {
        OrderPricing result = policy.apply(new OrderPricing(30_000, 30_000, false), Grade.NORMAL);

        assertThat(result.total()).isEqualTo(24_000);
    }

    @Test
    void 큰_금액도_한도만큼_할인한다() {
        OrderPricing result = policy.apply(new OrderPricing(300_000_000, 300_000_000, false), Grade.NORMAL);

        assertThat(result.total()).isEqualTo(299_990_000);
    }

    @Test
    void 할인_금액이_한도와_같으면_한도만큼_할인한다() {
        OrderPricing result = policy.apply(new OrderPricing(50_000, 50_000, false), Grade.NORMAL);

        assertThat(result.total()).isEqualTo(40_000);
    }

    @Test
    void 할인_금액이_한도를_넘으면_한도까지만_할인한다() {
        OrderPricing result = policy.apply(new OrderPricing(60_000, 57_000, false), Grade.GOLD);

        assertThat(result.total()).isEqualTo(47_000);
    }

    @Test
    void 할인_금액의_원_단위_미만은_버린다() {
        OrderPricing result = new LimitedRateCouponPolicy(15, 10_000)
                .apply(new OrderPricing(1_999, 1_999, false), Grade.NORMAL);

        // 1,999 × 15% = 299.85 → 299
        assertThat(result.total()).isEqualTo(1_700);
    }

    @Test
    void 쿠폰_종류_4는_한도_정률_쿠폰이다() {
        CouponPolicy created = new CouponPolicyFactory().create(new Coupon("LIMITED", 4, 0, 20, 10_000));

        assertThat(created).isEqualTo(new LimitedRateCouponPolicy(20, 10_000));
    }

    @Test
    void 기존_정률_쿠폰은_한도_없이_할인한다() {
        OrderPricing result = new CouponPolicyFactory().create(new Coupon("RATE", 2, 0, 20))
                .apply(new OrderPricing(100_000, 100_000, false), Grade.NORMAL);

        assertThat(result.total()).isEqualTo(80_000);
    }
}
