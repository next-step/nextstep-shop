package nextstep.coupon.domain;

import nextstep.coupon.domain.Coupon;
import nextstep.member.domain.Grade;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LimitedRateCouponPolicyTest {

    private final CouponPolicy policy = new LimitedRateCouponPolicy(20, 10_000);

    @Test
    void 할인_금액이_한도보다_작으면_할인율만큼_할인한다() {
        assertThat(policy.discount(30_000, 30_000, Grade.NORMAL)).isEqualTo(new CouponDiscount(6_000));
    }

    @Test
    void 할인_금액이_한도와_같으면_한도만큼_할인한다() {
        assertThat(policy.discount(50_000, 50_000, Grade.NORMAL)).isEqualTo(new CouponDiscount(10_000));
    }

    @Test
    void 할인_금액이_한도를_넘으면_한도까지만_할인한다() {
        // 57,000 × 20% = 11,400 → 한도 10,000
        assertThat(policy.discount(57_000, 60_000, Grade.GOLD)).isEqualTo(new CouponDiscount(10_000));
    }

    @Test
    void 큰_금액도_한도만큼_할인한다() {
        assertThat(policy.discount(300_000_000, 300_000_000, Grade.NORMAL)).isEqualTo(new CouponDiscount(10_000));
    }

    @Test
    void 할인_금액의_원_단위_미만은_버린다() {
        // 1,999 × 15% = 299.85 → 299
        assertThat(new LimitedRateCouponPolicy(15, 10_000).discount(1_999, 1_999, Grade.NORMAL))
                .isEqualTo(new CouponDiscount(299));
    }

    @Test
    void 쿠폰_종류_4는_한도_정률_쿠폰이다() {
        CouponPolicy created = new CouponPolicyFactory().create(new Coupon("LIMITED", 4, 0, 20, 10_000));

        assertThat(created).isEqualTo(new LimitedRateCouponPolicy(20, 10_000));
    }

    @Test
    void 기존_정률_쿠폰은_한도_없이_할인한다() {
        CouponDiscount result = new CouponPolicyFactory().create(new Coupon("RATE", 2, 0, 20))
                .discount(100_000, 100_000, Grade.NORMAL);

        assertThat(result).isEqualTo(new CouponDiscount(20_000));
    }
}
