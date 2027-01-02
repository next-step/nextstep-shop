package nextstep.order.domain;

import nextstep.common.domain.Money;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderLinesTest {

    @Test
    void 상품_금액_합계는_상품_가격과_수량을_곱해_모두_더한_값이다() {
        OrderLines lines = new OrderLines(List.of(
                new OrderLine(20_000, 2),
                new OrderLine(10_000, 1)));

        assertThat(lines.productTotal()).isEqualTo(new Money(50_000));
    }
}
