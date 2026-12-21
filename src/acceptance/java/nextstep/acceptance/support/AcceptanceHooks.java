package nextstep.acceptance.support;

import io.cucumber.java.Before;
import io.restassured.RestAssured;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.server.LocalServerPort;

public class AcceptanceHooks {

    @LocalServerPort
    int port;

    @Autowired
    DatabaseCleaner databaseCleaner;

    @Autowired
    TestClock testClock;

    @Before
    public void setUp() {
        RestAssured.port = port;
        databaseCleaner.clean();
        testClock.초기화한다(); // 앞 시나리오에서 정한 주문일이 남지 않게 한다
    }
}
