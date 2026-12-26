package nextstep.acceptance.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import nextstep.acceptance.support.ProductApi;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductSteps {

    private ExtractableResponse<Response> 등록_응답;

    /** 시나리오에 재고가 나오지 않는 주문은 재고 부족이 일어나지 않도록 넉넉하게 등록한다. */
    private static final int 넉넉한_재고 = 100;

    @Given("가격이 {int}원인 상품 {string}(이)(가) 있다")
    public void 상품이_있다(int 가격, String 이름) {
        assertThat(ProductApi.등록한다(이름, 가격, 넉넉한_재고).statusCode()).as("상품 등록 응답").isEqualTo(201);
    }

    @Given("가격이 {int}원이고 재고가 {int}개인 상품 {string}(이)(가) 있다")
    public void 재고가_정해진_상품이_있다(int 가격, int 재고, String 이름) {
        assertThat(ProductApi.등록한다(이름, 가격, 재고).statusCode()).as("상품 등록 응답").isEqualTo(201);
    }

    @When("이름이 {string}이고 가격이 {int}원, 재고가 {int}개인 상품을 등록한다")
    public void 상품을_등록한다(String 이름, int 가격, int 재고) {
        등록_응답 = ProductApi.등록한다(이름, 가격, 재고);
    }

    @Then("상품 등록은 {string} 사유로 거절된다")
    public void 상품_등록_거절(String 사유) {
        assertThat(등록_응답.statusCode()).as("상품 등록 응답").isEqualTo(400);
        assertThat(등록_응답.jsonPath().getString("message")).as("거절 사유").isEqualTo(사유);
    }

    @Then("상품 목록에서 {string}의 가격은 {int}원이다")
    public void 상품_가격(String 이름, int 가격) {
        Integer 조회한_가격 = ProductApi.이름으로_찾는다(이름, "price");
        assertThat(조회한_가격).as("상품 \"" + 이름 + "\"의 가격").isEqualTo(가격);
    }
}
