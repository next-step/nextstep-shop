package nextstep.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ClockConfig {

    /** 주문 날짜(일요일 할인)는 서버 시간대와 상관없이 한국 시간으로 판단한다. */
    public static final ZoneId SHOP_ZONE = ZoneId.of("Asia/Seoul");

    @Bean
    public Clock clock() {
        return Clock.system(SHOP_ZONE);
    }
}
