package nextstep.member.domain;

import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GradeTest {

    @Test
    void 일반_등급은_금액을_할인하지_않는다() {
        assertThat(Grade.NORMAL.applyDiscount(new Money(10_000))).isEqualTo(new Money(10_000));
    }

    @Test
    void 골드_등급은_5퍼센트를_할인한다() {
        assertThat(Grade.GOLD.applyDiscount(new Money(60_000))).isEqualTo(new Money(57_000));
    }

    @Test
    void 골드_등급의_할인_금액은_정수로_내림한다() {
        // 10,001 × 0.95 = 9,500.95 → 9,500
        assertThat(Grade.GOLD.applyDiscount(new Money(10_001))).isEqualTo(new Money(9_500));
    }

    @Test
    void VIP_등급은_10퍼센트를_할인한다() {
        assertThat(Grade.VIP.applyDiscount(new Money(60_000))).isEqualTo(new Money(54_000));
    }

    @Test
    void VIP_등급의_할인_금액은_정수로_내림한다() {
        // 10,001 × 0.9 = 9,000.9 → 9,000
        assertThat(Grade.VIP.applyDiscount(new Money(10_001))).isEqualTo(new Money(9_000));
    }

    @Test
    void 큰_금액도_할인_금액이_넘치지_않는다() {
        assertThat(Grade.GOLD.applyDiscount(new Money(2_000_000_000))).isEqualTo(new Money(1_900_000_000));
    }

    @Test
    void 일반_등급은_1퍼센트를_적립한다() {
        assertThat(Grade.NORMAL.earnPoint(new Money(30_000))).isEqualTo(new Point(300));
    }

    @Test
    void 골드_등급은_2퍼센트를_적립한다() {
        assertThat(Grade.GOLD.earnPoint(new Money(52_000))).isEqualTo(new Point(1_040));
    }

    @Test
    void VIP_등급은_3퍼센트를_적립한다() {
        assertThat(Grade.VIP.earnPoint(new Money(15_000))).isEqualTo(new Point(450));
    }

    @Test
    void 적립_포인트의_1포인트_미만은_버린다() {
        // 199 × 1% = 1.99 → 1, 33 × 3% = 0.99 → 0
        assertThat(Grade.NORMAL.earnPoint(new Money(199))).isEqualTo(new Point(1));
        assertThat(Grade.VIP.earnPoint(new Money(33))).isEqualTo(Point.ZERO);
    }

    @Test
    void 큰_금액도_적립_포인트가_넘치지_않는다() {
        assertThat(Grade.VIP.earnPoint(new Money(2_000_000_000))).isEqualTo(new Point(60_000_000));
    }

    @Test
    void VIP_등급만_VIP다() {
        assertThat(Grade.VIP.isVip()).isTrue();
        assertThat(Grade.GOLD.isVip()).isFalse();
        assertThat(Grade.NORMAL.isVip()).isFalse();
    }
}
