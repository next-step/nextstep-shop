package nextstep.member.domain;

import nextstep.common.domain.Money;
import nextstep.point.domain.Point;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GradeTest {

    @Test
    void 일반_등급은_할인하지_않는다() {
        assertThat(Grade.NORMAL.discount(new Money(20_000))).isEqualTo(new Money(20_000));
    }

    @Test
    void 골드_등급은_5퍼센트_할인하고_원_미만은_버린다() {
        assertThat(Grade.GOLD.discount(new Money(10_001))).isEqualTo(new Money(9_500));
    }

    @Test
    void VIP_등급은_10퍼센트_할인한다() {
        assertThat(Grade.VIP.discount(new Money(20_000))).isEqualTo(new Money(18_000));
    }

    @Test
    void VIP_등급만_배송비가_면제된다() {
        assertThat(Grade.NORMAL.isShippingFree()).isFalse();
        assertThat(Grade.GOLD.isShippingFree()).isFalse();
        assertThat(Grade.VIP.isShippingFree()).isTrue();
    }

    @Test
    void 일반_등급은_적립_대상_금액의_1퍼센트를_적립한다() {
        assertThat(Grade.NORMAL.earn(new Money(30_000))).isEqualTo(new Point(300));
    }

    @Test
    void 골드_등급은_적립_대상_금액의_2퍼센트를_적립한다() {
        assertThat(Grade.GOLD.earn(new Money(52_000))).isEqualTo(new Point(1_040));
    }

    @Test
    void VIP_등급은_적립_대상_금액의_3퍼센트를_적립한다() {
        assertThat(Grade.VIP.earn(new Money(15_000))).isEqualTo(new Point(450));
    }

    @Test
    void 적립_포인트의_1포인트_미만은_버린다() {
        // 12,399 × 1% = 123.99
        assertThat(Grade.NORMAL.earn(new Money(12_399))).isEqualTo(new Point(123));
    }
}
