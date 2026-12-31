package nextstep.acceptance.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import nextstep.acceptance.support.CouponApi;

import static org.assertj.core.api.Assertions.assertThat;

public class CouponSteps {

    private ExtractableResponse<Response> 등록_응답;

    @When("할인율이 {int}%이고 할인 한도가 없는 정률 쿠폰 {string}(을)(를) 등록한다")
    public void 할인_한도_없이_한도_정률_쿠폰을_등록한다(int 할인율, String 코드) {
        등록_응답 = CouponApi.할인_한도_없이_한도_정률_쿠폰을_등록한다(코드, 할인율);
    }

    @When("할인율이 {int}%이고 할인 한도가 {int}원인 정률 쿠폰 {string}(을)(를) 등록한다")
    public void 한도_정률_쿠폰을_등록한다(int 할인율, int 할인_한도, String 코드) {
        등록_응답 = CouponApi.한도_정률_쿠폰을_등록한다(코드, 할인율, 할인_한도);
    }

    @When("할인율이 {int}%인 정률 쿠폰 {string}(을)(를) 등록한다")
    public void 정률_쿠폰을_등록한다(int 할인율, String 코드) {
        등록_응답 = CouponApi.정률_쿠폰을_등록한다(코드, 할인율);
    }

    @When("할인 금액이 {int}원인 정액 쿠폰 {string}(을)(를) 등록한다")
    public void 정액_쿠폰을_등록한다(int 할인_금액, String 코드) {
        등록_응답 = CouponApi.정액_쿠폰을_등록한다(코드, 할인_금액);
    }

    @When("코드 없이 할인 금액이 {int}원인 정액 쿠폰을 등록한다")
    public void 코드_없이_정액_쿠폰을_등록한다(int 할인_금액) {
        등록_응답 = CouponApi.코드_없이_정액_쿠폰을_등록한다(할인_금액);
    }

    @When("종류가 {int}인 쿠폰 {string}(을)(를) 등록한다")
    public void 종류로_쿠폰을_등록한다(int 종류, String 코드) {
        등록_응답 = CouponApi.종류로_등록한다(코드, 종류);
    }

    @Then("쿠폰 {string}(을)(를) 조회하면 {string} 사유로 찾을 수 없다")
    public void 쿠폰을_찾을_수_없다(String 코드, String 사유) {
        ExtractableResponse<Response> response = CouponApi.조회한다(코드);
        assertThat(response.statusCode()).as("쿠폰 조회 응답").isEqualTo(404);
        assertThat(response.jsonPath().getString("message")).as("사유").isEqualTo(사유);
    }

    @Then("쿠폰 등록은 {string} 사유로 거절된다")
    public void 쿠폰_등록_거절(String 사유) {
        assertThat(등록_응답.statusCode()).as("쿠폰 등록 응답").isEqualTo(400);
        assertThat(등록_응답.jsonPath().getString("message")).as("거절 사유").isEqualTo(사유);
    }

    @Given("할인 금액이 {int}원인 정액 쿠폰 {string}(이)(가) 있다")
    public void 정액_쿠폰이_있다(int 할인_금액, String 코드) {
        assertThat(CouponApi.정액_쿠폰을_등록한다(코드, 할인_금액).statusCode()).as("쿠폰 등록 응답").isEqualTo(201);
    }

    @Given("할인율이 {int}%인 정률 쿠폰 {string}(이)(가) 있다")
    public void 정률_쿠폰이_있다(int 할인율, String 코드) {
        assertThat(CouponApi.정률_쿠폰을_등록한다(코드, 할인율).statusCode()).as("쿠폰 등록 응답").isEqualTo(201);
    }

    @Given("할인율이 {int}%이고 할인 한도가 {int}원인 정률 쿠폰 {string}(이)(가) 있다")
    public void 한도_정률_쿠폰이_있다(int 할인율, int 할인_한도, String 코드) {
        assertThat(CouponApi.한도_정률_쿠폰을_등록한다(코드, 할인율, 할인_한도).statusCode()).as("쿠폰 등록 응답").isEqualTo(201);
    }

    @Given("무료 배송 쿠폰 {string}(이)(가) 있다")
    public void 무료_배송_쿠폰이_있다(String 코드) {
        assertThat(CouponApi.무료_배송_쿠폰을_등록한다(코드).statusCode()).as("쿠폰 등록 응답").isEqualTo(201);
    }

    @Then("쿠폰 {string}(을)(를) 조회하면 할인 금액은 {int}원이다")
    public void 쿠폰_할인_금액(String 코드, int 할인_금액) {
        assertThat(조회한다(코드).jsonPath().getInt("amount")).as("쿠폰 \"" + 코드 + "\"의 할인 금액").isEqualTo(할인_금액);
    }

    @Then("쿠폰 {string}(을)(를) 조회하면 할인율은 {int}%이다")
    public void 쿠폰_할인율(String 코드, int 할인율) {
        assertThat(조회한다(코드).jsonPath().getInt("rate")).as("쿠폰 \"" + 코드 + "\"의 할인율").isEqualTo(할인율);
    }

    private ExtractableResponse<Response> 조회한다(String 코드) {
        ExtractableResponse<Response> response = CouponApi.조회한다(코드);
        assertThat(response.statusCode()).as("쿠폰 조회 응답").isEqualTo(200);
        return response;
    }
}
