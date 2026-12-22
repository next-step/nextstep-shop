package nextstep.acceptance.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nextstep.acceptance.support.OrderApi;
import nextstep.acceptance.support.ProductApi;
import nextstep.acceptance.support.ScenarioContext;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderSteps {

    private final ScenarioContext context;

    public OrderSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("{string}(이)(가) {string} {int}개를 주문하면")
    public void 주문한다(String 회원, String 상품, int 수량) {
        주문한다(회원, 상품, 수량, null);
    }

    @When("{string}(이)(가) {string} {int}개를 쿠폰 {string}(으)로 주문하면")
    public void 주문한다(String 회원, String 상품, int 수량, String 쿠폰) {
        context.response = OrderApi.주문한다(context.회원(회원), ProductApi.이름으로_id를_찾는다(상품), 수량, 쿠폰);
    }

    @When("{string}(이)(가) {int}포인트를 써서 {string} {int}개를 주문하면")
    public void 포인트를_써서_주문한다(String 회원, int 사용_포인트, String 상품, int 수량) {
        context.response = OrderApi.포인트를_써서_주문한다(context.회원(회원), ProductApi.이름으로_id를_찾는다(상품), 수량, 사용_포인트);
    }

    @Then("결제 금액은 {int}원이다")
    public void 결제_금액(int 결제_금액) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getInt("total")).as("결제 금액").isEqualTo(결제_금액);
    }

    @Then("주문은 {string} 사유로 실패한다")
    public void 주문_실패(String 거절_사유) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(400);
        assertThat(context.response.jsonPath().getString("message")).as("거절 사유").isEqualTo(거절_사유);
    }
}
