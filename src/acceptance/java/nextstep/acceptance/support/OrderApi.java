package nextstep.acceptance.support;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public final class OrderApi {

    private OrderApi() {
    }

    /** 쿠폰 코드가 null이면 쿠폰 없이 주문한다. 사용할 포인트는 보내지 않는다. */
    public static ExtractableResponse<Response> 주문한다(Long 회원_id, List<Long> 상품_ids, List<Integer> 수량들, String 쿠폰_코드) {
        return 주문한다(회원_id, 상품_ids, 수량들, 쿠폰_코드, null);
    }

    /** 사용할 포인트가 null이면 요청 바디에 넣지 않는다. 형식이 틀린 요청을 보내려고 Object로 받는다. */
    public static ExtractableResponse<Response> 주문한다(
            Long 회원_id, List<Long> 상품_ids, List<Integer> 수량들, String 쿠폰_코드, Object 사용_포인트) {
        Map<String, Object> body = new HashMap<>();
        if (사용_포인트 != null) {
            body.put("usePoint", 사용_포인트);
        }
        body.put("memberId", 회원_id);
        body.put("productIds", 상품_ids);
        body.put("quantities", 수량들);
        body.put("couponCode", 쿠폰_코드);
        return given().contentType(JSON).body(body)
                .when().post("/orders")
                .then().extract();
    }
}
