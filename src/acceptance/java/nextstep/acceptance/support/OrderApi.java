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

    /** 상품 하나를 주문한다. 쿠폰 코드가 null이면 쿠폰 없이 주문한다. */
    public static ExtractableResponse<Response> 주문한다(Long 회원_id, Long 상품_id, int 수량, String 쿠폰_코드) {
        return 주문한다(주문_요청(회원_id, 상품_id, 수량, 쿠폰_코드));
    }

    /** 상품 하나를 쿠폰 없이, 포인트를 사용해 주문한다. */
    public static ExtractableResponse<Response> 포인트를_사용해_주문한다(Long 회원_id, Long 상품_id, int 수량, int 사용_포인트) {
        Map<String, Object> body = 주문_요청(회원_id, 상품_id, 수량, null);
        body.put("usePoint", 사용_포인트);
        return 주문한다(body);
    }

    private static Map<String, Object> 주문_요청(Long 회원_id, Long 상품_id, int 수량, String 쿠폰_코드) {
        Map<String, Object> body = new HashMap<>();
        body.put("memberId", 회원_id);
        body.put("productIds", List.of(상품_id));
        body.put("quantities", List.of(수량));
        body.put("couponCode", 쿠폰_코드);
        return body;
    }

    private static ExtractableResponse<Response> 주문한다(Map<String, Object> body) {
        return given().contentType(JSON).body(body)
                .when().post("/orders")
                .then().extract();
    }
}
