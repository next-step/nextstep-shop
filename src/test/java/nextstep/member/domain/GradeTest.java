package nextstep.member.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class GradeTest {

    @ParameterizedTest(name = "{0}: {1} → {2}")
    @CsvSource({
            "NORMAL, 60000, 60000",
            "GOLD, 60000, 57000",
            "VIP, 60000, 54000"
    })
    void 등급에_따라_할인한_금액을_돌려준다(Grade grade, int amount, int expected) {
        assertThat(grade.discount(amount)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}: {1} → {2}")
    @CsvSource({
            "GOLD, 60001, 57000",
            "VIP, 60009, 54008"
    })
    void 할인한_금액의_원_미만은_버린다(Grade grade, int amount, int expected) {
        // 60,001 × 0.95 = 57,000.95 → 57,000 / 60,009 × 0.9 = 54,008.1 → 54,008
        assertThat(grade.discount(amount)).isEqualTo(expected);
    }

    @Test
    void VIP만_배송비가_면제된다() {
        assertThat(Grade.VIP.isShippingFree()).isTrue();
        assertThat(Grade.GOLD.isShippingFree()).isFalse();
        assertThat(Grade.NORMAL.isShippingFree()).isFalse();
    }

    @Test
    void VIP인지_알려_준다() {
        assertThat(Grade.VIP.isVip()).isTrue();
        assertThat(Grade.GOLD.isVip()).isFalse();
        assertThat(Grade.NORMAL.isVip()).isFalse();
    }

    @ParameterizedTest(name = "{0}: {1} → {2}")
    @CsvSource({
            "NORMAL, 30000, 300",
            "GOLD, 52000, 1040",
            "VIP, 15000, 450"
    })
    void 등급에_따라_적립할_포인트를_돌려준다(Grade grade, int amount, int expected) {
        assertThat(grade.earnedPoint(amount)).isEqualTo(new Point(expected));
    }

    @Test
    void 적립할_포인트의_1포인트_미만은_버린다() {
        // 10,050 × 1% = 100.5 → 100
        assertThat(Grade.NORMAL.earnedPoint(10_050)).isEqualTo(new Point(100));
    }
}
