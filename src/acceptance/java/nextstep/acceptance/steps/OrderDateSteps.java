package nextstep.acceptance.steps;

import io.cucumber.java.en.Given;
import nextstep.acceptance.support.DayNames;
import nextstep.acceptance.support.ScenarioClock;

public class OrderDateSteps {

    private final ScenarioClock clock;

    public OrderDateSteps(ScenarioClock clock) {
        this.clock = clock;
    }

    @Given("주문일은 {string}이다")
    public void 주문일을_정한다(String 요일) {
        clock.주문일을_정한다(DayNames.날짜(요일));
    }
}
