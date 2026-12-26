package nextstep.coupon.domain;

import nextstep.common.domain.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponTypeTest {

    @ParameterizedTest
    @CsvSource({"1, FIXED_AMOUNT", "2, FIXED_RATE", "3, FREE_SHIPPING", "4, LIMITED_RATE"})
    void 번호로_쿠폰_종류를_찾는다(int code, CouponType expected) {
        assertThat(CouponType.from(code)).isEqualTo(expected);
        assertThat(expected.code()).isEqualTo(code);
    }

    @Test
    void 모르는_번호면_거절한다() {
        assertThatThrownBy(() -> CouponType.from(9))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("알 수 없는 쿠폰 종류입니다: 9");
    }

    @Test
    void 저장된_값을_읽을_때_모르는_번호면_빈_값이다() {
        assertThat(CouponType.find(9)).isEmpty();
    }
}
