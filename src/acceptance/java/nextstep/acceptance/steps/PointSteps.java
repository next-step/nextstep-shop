package nextstep.acceptance.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import nextstep.acceptance.support.OrderApi;
import nextstep.acceptance.support.PointApi;
import nextstep.acceptance.support.PointFixture;
import nextstep.acceptance.support.ProductApi;
import nextstep.acceptance.support.ScenarioContext;

import static org.assertj.core.api.Assertions.assertThat;

public class PointSteps {

    private final ScenarioContext context;
    private final PointFixture pointFixture;

    public PointSteps(ScenarioContext context, PointFixture pointFixture) {
        this.context = context;
        this.pointFixture = pointFixture;
    }

    @Given("{string}에게 {int}포인트가 있다")
    public void 보유_포인트가_있다(String 회원, int 포인트) {
        pointFixture.보유_포인트를_저장한다(context.회원(회원), 포인트);
    }

    @When("{string}(이)(가) {string} {int}개를 {int}포인트를 사용해 주문하면")
    public void 포인트를_사용해_주문하면(String 회원, String 상품, int 수량, int 사용_포인트) {
        context.response = OrderApi.포인트를_사용해_주문한다(
                context.회원(회원), ProductApi.이름으로_id를_찾는다(상품), 수량, 사용_포인트);
    }

    @Then("사용한 포인트는 {int}포인트이다")
    public void 사용한_포인트(int 사용한_포인트) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getInt("usedPoint")).as("사용한 포인트").isEqualTo(사용한_포인트);
    }

    @Then("적립 포인트는 {int}포인트이다")
    public void 적립_포인트(int 적립_포인트) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getInt("earnedPoint")).as("적립 포인트").isEqualTo(적립_포인트);
    }

    @Then("{string}의 보유 포인트를 조회하면 {int}포인트이다")
    public void 보유_포인트(String 회원, int 보유_포인트) {
        ExtractableResponse<Response> response = PointApi.보유_포인트를_조회한다(context.회원(회원));
        assertThat(response.statusCode()).as("포인트 조회 응답").isEqualTo(200);
        assertThat(response.jsonPath().getInt("point")).as("\"" + 회원 + "\"의 보유 포인트").isEqualTo(보유_포인트);
    }
}
