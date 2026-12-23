package nextstep.acceptance.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nextstep.acceptance.support.MemberApi;
import nextstep.acceptance.support.PointFixture;
import nextstep.acceptance.support.ScenarioContext;

import static org.assertj.core.api.Assertions.assertThat;

public class PointSteps {

    private final ScenarioContext context;
    private final PointFixture pointFixture;

    public PointSteps(ScenarioContext context, PointFixture pointFixture) {
        this.context = context;
        this.pointFixture = pointFixture;
    }

    @Given("{string}의 보유 포인트는 {int}이다")
    public void 보유_포인트가_있다(String 회원_이름, int 포인트) {
        pointFixture.보유_포인트를_저장한다(context.회원(회원_이름), 포인트);
    }

    @When("{string}(이)(가) 보유 포인트를 조회하면")
    public void 보유_포인트를_조회한다(String 회원_이름) {
        context.response = MemberApi.보유_포인트를_조회한다(context.회원(회원_이름));
    }

    @Then("조회한 보유 포인트는 {int}이다")
    public void 조회한_보유_포인트(int 포인트) {
        assertThat(context.response.statusCode()).as("포인트 조회 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getInt("point")).as("보유 포인트").isEqualTo(포인트);
    }

    @Then("사용한 포인트는 {int}이다")
    public void 사용한_포인트(int 포인트) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getObject("usedPoint", Integer.class)).as("사용한 포인트").isEqualTo(포인트);
    }

    @Then("적립 포인트는 {int}이다")
    public void 적립_포인트(int 포인트) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getObject("earnedPoint", Integer.class)).as("적립 포인트").isEqualTo(포인트);
    }

    /** 주문 응답을 덮어쓰지 않도록 조회 결과를 context에 두지 않는다. */
    @Then("{string}의 주문 후 보유 포인트는 {int}이다")
    public void 주문_후_보유_포인트(String 회원_이름, int 포인트) {
        int 보유_포인트 = MemberApi.보유_포인트를_조회한다(context.회원(회원_이름)).jsonPath().getInt("point");
        assertThat(보유_포인트).as("주문 후 보유 포인트").isEqualTo(포인트);
    }
}
