package nextstep.common.log;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MaskingTest {

    @Test
    void 카드_번호는_끝_4자리만_남긴다() {
        assertThat(Masking.cardNo("1234-5678-9012-3456")).isEqualTo("****3456");
    }

    @Test
    void 카드_번호가_없거나_짧으면_모두_가린다() {
        assertThat(Masking.cardNo(null)).isEqualTo("****");
        assertThat(Masking.cardNo("123")).isEqualTo("****");
    }

    @Test
    void 이메일은_아이디_첫_글자와_도메인만_남긴다() {
        assertThat(Masking.email("chulsoo@example.com")).isEqualTo("c***@example.com");
    }

    @Test
    void 이메일이_없거나_형식이_아니면_모두_가린다() {
        assertThat(Masking.email(null)).isEqualTo("***");
        assertThat(Masking.email("@example.com")).isEqualTo("***");
        assertThat(Masking.email("chulsoo")).isEqualTo("***");
    }
}
