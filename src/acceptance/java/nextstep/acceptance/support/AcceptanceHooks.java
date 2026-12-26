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
    MutableClock clock;

    @Autowired
    RecordingNotificationGateway notifications;

    @Before
    public void setUp() {
        RestAssured.port = port;
        databaseCleaner.clean();
        clock.set(AcceptanceClockConfig.기준_월요일.atStartOfDay(clock.getZone()).toInstant());
        notifications.clear();
    }
}
