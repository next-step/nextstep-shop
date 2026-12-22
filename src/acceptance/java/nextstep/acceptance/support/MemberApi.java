package nextstep.acceptance.support;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public final class MemberApi {

    private MemberApi() {
    }

    public static ExtractableResponse<Response> 가입한다(String 이름) {
        return given().contentType(JSON).body(Map.of("name", 이름))
                .when().post("/members")
                .then().extract();
    }

    public static ExtractableResponse<Response> 조회한다(String 위치) {
        return given()
                .when().get(위치)
                .then().extract();
    }

    public static ExtractableResponse<Response> 등급을_변경한다(String 위치, String 등급) {
        return given().contentType(JSON).body(Map.of("grade", 등급))
                .when().put(위치 + "/grade")
                .then().extract();
    }

    public static ExtractableResponse<Response> 보유_포인트를_조회한다(Long 회원_id) {
        return given()
                .when().get("/members/{id}/points", 회원_id)
                .then().extract();
    }
}
