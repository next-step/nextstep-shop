package nextstep.acceptance.support;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** 시나리오마다 주문일을 바꿀 수 있는 시계. 지정하지 않으면 평일(월요일)이다. */
public class ScenarioClock extends Clock {

    static final LocalDate 기본_주문일 = DayNames.날짜("월요일");

    private final ZoneId zone = ZoneId.systemDefault();

    /** 시나리오 스레드가 쓰고 요청을 처리하는 스레드가 읽는다. */
    private volatile LocalDate date = 기본_주문일;

    public void 주문일을_정한다(LocalDate date) {
        this.date = date;
    }

    public void 되돌린다() {
        this.date = 기본_주문일;
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return date.atStartOfDay(zone).toInstant();
    }
}
