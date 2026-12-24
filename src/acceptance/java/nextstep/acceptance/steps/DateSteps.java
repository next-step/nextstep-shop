package nextstep.acceptance.steps;

import io.cucumber.java.en.Given;
import nextstep.acceptance.support.AcceptanceClockConfig;
import nextstep.acceptance.support.MutableClock;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.DayOfWeek;

public class DateSteps {

    private static final String 요일들 = "월화수목금토일";

    @Autowired
    MutableClock clock;

    @Given("^주문일은 ([월화수목금토일])요일이다$")
    public void 주문일은_요일이다(String 요일) {
        DayOfWeek dayOfWeek = DayOfWeek.of(요일들.indexOf(요일) + 1);
        clock.set(AcceptanceClockConfig.이번_주(dayOfWeek).atStartOfDay(clock.getZone()).toInstant());
    }
}
