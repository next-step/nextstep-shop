package nextstep.acceptance.support;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * 인수 테스트의 현재 날짜는 기본적으로 평일(월요일)이다.
 * 일요일 할인이 시나리오 금액을 실행 요일에 따라 바꾸지 않게 하기 위해서다.
 * 요일이 필요한 시나리오는 "주문일은 N요일이다" 스텝으로 바꾼다.
 */
@Configuration
public class AcceptanceClockConfig {

    /** 2026-12-14는 월요일이다. */
    public static final LocalDate 기준_월요일 = LocalDate.of(2026, 12, 14);

    @Bean
    @Primary
    public MutableClock acceptanceClock() {
        ZoneId zone = ZoneId.systemDefault();
        return new MutableClock(기준_월요일.atStartOfDay(zone).toInstant(), zone);
    }

    public static LocalDate 이번_주(DayOfWeek 요일) {
        return 기준_월요일.plusDays(요일.getValue() - DayOfWeek.MONDAY.getValue());
    }
}
