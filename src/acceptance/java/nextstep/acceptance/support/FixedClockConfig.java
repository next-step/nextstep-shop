package nextstep.acceptance.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * 일요일에는 주문 금액에서 1,000원이 빠진다.
 * 인수 테스트가 실제 요일에 흔들리지 않도록 시계를 시나리오가 정하게 한다.
 */
@TestConfiguration
public class FixedClockConfig {

    @Bean
    @Primary
    public ScenarioClock scenarioClock() {
        return new ScenarioClock();
    }
}
