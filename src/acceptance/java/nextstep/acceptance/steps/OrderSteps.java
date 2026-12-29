package nextstep.acceptance.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import nextstep.acceptance.support.OrderApi;
import nextstep.acceptance.support.ProductApi;
import nextstep.acceptance.support.RecordingNotificationGateway;
import nextstep.acceptance.support.ScenarioContext;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/** 스텝 정의 객체는 시나리오마다 새로 만들어지므로 주문 응답을 필드에 둔다. */
public class OrderSteps {

    private final ScenarioContext context;
    private final RecordingNotificationGateway notifications;

    private ExtractableResponse<Response> 주문_응답;
    private final List<Integer> 동시_주문_상태들 = new ArrayList<>();

    public OrderSteps(ScenarioContext context, RecordingNotificationGateway notifications) {
        this.context = context;
        this.notifications = notifications;
    }

    @When("회원 {string}(이)(가) 상품 {string}(을)(를) {int}개 쿠폰 없이 주문한다")
    public void 쿠폰_없이_주문한다(String 회원_이름, String 상품_이름, int 수량) {
        주문한다(회원_이름, 상품_이름, 수량, null);
    }

    @When("회원 {string}(이)(가) 상품 {string}(을)(를) {int}개 쿠폰 {string}(을)(를) 사용해 주문한다")
    public void 쿠폰을_사용해_주문한다(String 회원_이름, String 상품_이름, int 수량, String 쿠폰_코드) {
        주문한다(회원_이름, 상품_이름, 수량, 쿠폰_코드);
    }

    @When("회원 {string}(이)(가) 상품 {string}(을)(를) {int}개 {int}포인트를 사용해 주문한다")
    public void 포인트를_사용해_주문한다(String 회원_이름, String 상품_이름, int 수량, int 사용_포인트) {
        Long 상품_id = ProductApi.이름으로_id를_찾는다(상품_이름);
        주문_응답 = OrderApi.주문한다(context.회원(회원_이름), List.of(상품_id), List.of(수량), null, 사용_포인트);
    }

    @When("회원 {string}(이)(가) 상품 {string}(을)(를) {int}개와 {int}개로 나눠 주문한다")
    public void 같은_상품을_나눠_주문한다(String 회원_이름, String 상품_이름, int 첫째_수량, int 둘째_수량) {
        Long 상품_id = ProductApi.이름으로_id를_찾는다(상품_이름);
        주문_응답 = OrderApi.주문한다(context.회원(회원_이름), List.of(상품_id, 상품_id), List.of(첫째_수량, 둘째_수량), null);
    }

    @When("회원 {string}(이)(가) 상품 {string}(을)(를) 수량 없이 주문한다")
    public void 수량_없이_주문한다(String 회원_이름, String 상품_이름) {
        Long 상품_id = ProductApi.이름으로_id를_찾는다(상품_이름);
        주문_응답 = OrderApi.주문한다(context.회원(회원_이름), List.of(상품_id), List.of(), null);
    }

    @When("회원 {string}(이)(가) 상품 없이 주문한다")
    public void 상품_없이_주문한다(String 회원_이름) {
        주문_응답 = OrderApi.주문한다(context.회원(회원_이름), List.of(), List.of(), null);
    }

    @When("회원 {string}(이)(가) 없는 상품 {int}번을 {int}개 주문한다")
    public void 없는_상품을_주문한다(String 회원_이름, int 상품_번호, int 수량) {
        주문_응답 = OrderApi.주문한다(context.회원(회원_이름), List.of((long) 상품_번호), List.of(수량), null);
    }

    @When("없는 회원 {int}번이 상품 {string}(을)(를) {int}개 주문한다")
    public void 없는_회원으로_주문한다(int 회원_번호, String 상품_이름, int 수량) {
        Long 상품_id = ProductApi.이름으로_id를_찾는다(상품_이름);
        주문_응답 = OrderApi.주문한다((long) 회원_번호, List.of(상품_id), List.of(수량), null);
    }

    @When("회원 {string}(이)(가) 상품 {string}(을)(를) {int}개 사용 포인트 {string}(으)로 주문한다")
    public void 사용_포인트를_문자열로_보내_주문한다(String 회원_이름, String 상품_이름, int 수량, String 사용_포인트) {
        Long 상품_id = ProductApi.이름으로_id를_찾는다(상품_이름);
        주문_응답 = OrderApi.주문한다(context.회원(회원_이름), List.of(상품_id), List.of(수량), null, 사용_포인트);
    }

    @When("회원 {string}(이)(가) 상품 {string}(을)(를) 1개씩 {int}번 동시에 주문한다")
    public void 동시에_주문한다(String 회원_이름, String 상품_이름, int 횟수) throws Exception {
        Long 회원_id = context.회원(회원_이름);
        Long 상품_id = ProductApi.이름으로_id를_찾는다(상품_이름);
        ExecutorService executor = Executors.newFixedThreadPool(횟수);
        CountDownLatch 출발선 = new CountDownLatch(1);
        List<Future<Integer>> 결과들 = new ArrayList<>();
        for (int i = 0; i < 횟수; i++) {
            결과들.add(executor.submit(() -> {
                출발선.await();
                return OrderApi.주문한다(회원_id, List.of(상품_id), List.of(1), null).statusCode();
            }));
        }
        출발선.countDown();
        동시_주문_상태들.clear();
        for (Future<Integer> 결과 : 결과들) {
            동시_주문_상태들.add(결과.get());
        }
        executor.shutdown();
    }

    @Then("주문 {int}건은 성공하고 {int}건은 거절된다")
    public void 동시_주문_결과(int 성공, int 거절) {
        assertThat(동시_주문_상태들.stream().filter(상태 -> 상태 == 200).count()).as("성공한 주문").isEqualTo(성공);
        assertThat(동시_주문_상태들.stream().filter(상태 -> 상태 == 400).count()).as("거절된 주문").isEqualTo(거절);
    }

    @Then("주문 완료 메일 {int}통이 발송된다")
    public void 주문_완료_메일_건수(int 건수) {
        assertThat(notifications.contents()).as("발송한 주문 완료 메일").hasSize(건수);
    }

    @Then("주문 완료 메일 내용은 {string}이다")
    public void 주문_완료_메일_내용(String 내용) {
        assertThat(notifications.contents()).as("발송한 주문 완료 메일").containsExactly(내용);
    }

    @Then("주문 금액은 {int}원이다")
    public void 주문_금액(int 금액) {
        assertThat(주문_응답.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(주문_응답.jsonPath().getInt("total")).as("주문 금액").isEqualTo(금액);
    }

    @Then("사용한 포인트는 {int}이다")
    public void 사용한_포인트(int 포인트) {
        assertThat(주문_응답.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(주문_응답.jsonPath().getInt("usedPoint")).as("사용한 포인트").isEqualTo(포인트);
    }

    @Then("적립한 포인트는 {int}이다")
    public void 적립한_포인트(int 포인트) {
        assertThat(주문_응답.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(주문_응답.jsonPath().getInt("earnedPoint")).as("적립한 포인트").isEqualTo(포인트);
    }

    @Then("주문은 {string} 사유로 거절된다")
    public void 주문_거절(String 사유) {
        assertThat(주문_응답.statusCode()).as("주문 응답").isEqualTo(400);
        assertThat(주문_응답.jsonPath().getString("message")).as("거절 사유").isEqualTo(사유);
    }

    @Then("주문은 {string} 사유로 찾을 수 없다")
    public void 주문_대상을_찾을_수_없다(String 사유) {
        assertThat(주문_응답.statusCode()).as("주문 응답").isEqualTo(404);
        assertThat(주문_응답.jsonPath().getString("message")).as("사유").isEqualTo(사유);
    }

    @Then("상품 {string}의 재고는 {int}개이다")
    public void 상품_재고(String 상품_이름, int 재고) {
        Integer 조회한_재고 = ProductApi.이름으로_찾는다(상품_이름, "stock");
        assertThat(조회한_재고).as("상품 \"" + 상품_이름 + "\"의 재고").isEqualTo(재고);
    }

    private void 주문한다(String 회원_이름, String 상품_이름, int 수량, String 쿠폰_코드) {
        Long 회원_id = context.회원(회원_이름);
        Long 상품_id = ProductApi.이름으로_id를_찾는다(상품_이름);
        주문_응답 = OrderApi.주문한다(회원_id, List.of(상품_id), List.of(수량), 쿠폰_코드);
    }
}
