package nextstep.point.domain;

import nextstep.common.domain.Money;
import nextstep.member.domain.Grade;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EarningRateTest {

    @Test
    void 일반_등급은_적립_대상_금액의_1퍼센트를_적립한다() {
        assertThat(new EarningRate(Grade.NORMAL).earn(new Money(30_000))).isEqualTo(new Point(300));
    }

    @Test
    void 골드_등급은_적립_대상_금액의_2퍼센트를_적립한다() {
        assertThat(new EarningRate(Grade.GOLD).earn(new Money(52_000))).isEqualTo(new Point(1_040));
    }

    @Test
    void VIP_등급은_적립_대상_금액의_3퍼센트를_적립한다() {
        assertThat(new EarningRate(Grade.VIP).earn(new Money(15_000))).isEqualTo(new Point(450));
    }

    @Test
    void 적립_포인트의_1포인트_미만은_버린다() {
        // 12,399 × 1% = 123.99
        assertThat(new EarningRate(Grade.NORMAL).earn(new Money(12_399))).isEqualTo(new Point(123));
    }
}
