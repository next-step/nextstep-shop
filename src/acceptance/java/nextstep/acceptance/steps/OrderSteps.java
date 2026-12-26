package nextstep.acceptance.steps;

import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nextstep.acceptance.support.OrderApi;
import nextstep.acceptance.support.ProductApi;
import nextstep.acceptance.support.ScenarioClock;
import nextstep.acceptance.support.ScenarioContext;

import java.time.DayOfWeek;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderSteps {

    private static final List<String> 요일_이름 = List.of("월", "화", "수", "목", "금", "토", "일");

    private final ScenarioContext context;
    private final ScenarioClock clock;

    public OrderSteps(ScenarioContext context, ScenarioClock clock) {
        this.context = context;
        this.clock = clock;
    }

    @ParameterType("[월화수목금토일]요일")
    public DayOfWeek 요일(String 이름) {
        return DayOfWeek.of(요일_이름.indexOf(이름.substring(0, 1)) + 1);
    }

    @Given("주문일은 {요일}이다")
    public void 주문일은(DayOfWeek 요일) {
        clock.요일로_바꾼다(요일);
    }

    @When("{string}(이)(가) {string} {int}개를 주문하면")
    public void 주문하면(String 회원, String 상품, int 수량) {
        주문한다(회원, 상품, 수량, null);
    }

    @When("{string}(이)(가) {string} {int}개를 쿠폰 {string}(으)로 주문하면")
    public void 쿠폰으로_주문하면(String 회원, String 상품, int 수량, String 쿠폰) {
        주문한다(회원, 상품, 수량, 쿠폰);
    }

    @Then("결제 금액은 {int}원이다")
    public void 결제_금액(int 결제_금액) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getInt("total")).as("결제 금액").isEqualTo(결제_금액);
    }

    @Then("주문은 {string} 사유로 실패한다")
    public void 주문_실패(String 사유) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(400);
        assertThat(context.response.jsonPath().getString("message")).as("실패 사유").isEqualTo(사유);
    }

    private void 주문한다(String 회원, String 상품, int 수량, String 쿠폰) {
        context.response = OrderApi.주문한다(context.회원(회원), ProductApi.이름으로_id를_찾는다(상품), 수량, 쿠폰);
    }
}
