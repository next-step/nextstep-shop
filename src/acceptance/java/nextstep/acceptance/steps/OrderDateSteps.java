package nextstep.acceptance.steps;

import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Given;
import nextstep.acceptance.support.TestClock;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Map;

/** 주문일(요일)을 정한다. 일요일 할인 때문에 실행하는 날에 따라 결과가 달라지지 않게 한다. */
public class OrderDateSteps {

    /** 요일만 맞으면 되므로 기준 주의 날짜를 쓴다. 2026-12-14는 월요일이다. */
    private static final LocalDate 기준_월요일 = LocalDate.of(2026, 12, 14);

    private static final Map<String, DayOfWeek> 요일들 = Map.of(
            "월요일", DayOfWeek.MONDAY,
            "화요일", DayOfWeek.TUESDAY,
            "수요일", DayOfWeek.WEDNESDAY,
            "목요일", DayOfWeek.THURSDAY,
            "금요일", DayOfWeek.FRIDAY,
            "토요일", DayOfWeek.SATURDAY,
            "일요일", DayOfWeek.SUNDAY);

    private final TestClock testClock;

    public OrderDateSteps(TestClock testClock) {
        this.testClock = testClock;
    }

    @ParameterType("[월화수목금토일]요일")
    public DayOfWeek 요일(String 이름) {
        return 요일들.get(이름);
    }

    @Given("주문일은 {요일}이다")
    public void 주문일은_요일이다(DayOfWeek 요일) {
        testClock.고정한다(기준_월요일.with(TemporalAdjusters.nextOrSame(요일)));
    }
}
