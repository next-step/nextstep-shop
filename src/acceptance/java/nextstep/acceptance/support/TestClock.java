package nextstep.acceptance.support;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** 인수 테스트에서 주문일을 정할 수 있는 Clock. 운영용 Clock 대신 주입된다. */
@Component
@Primary
public class TestClock extends Clock {

    private Clock clock = Clock.systemDefaultZone();

    public void 고정한다(LocalDate date) {
        ZoneId zone = ZoneId.systemDefault();
        clock = Clock.fixed(date.atStartOfDay(zone).toInstant(), zone);
    }

    public void 초기화한다() {
        clock = Clock.systemDefaultZone();
    }

    @Override
    public ZoneId getZone() {
        return clock.getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return clock.withZone(zone);
    }

    @Override
    public Instant instant() {
        return clock.instant();
    }
}
