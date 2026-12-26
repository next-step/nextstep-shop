package nextstep.acceptance.support;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/** 인수 테스트는 실제 메일 발송(EmailSender) 대신 보낸 메일을 기록하는 대역을 쓴다. */
@Configuration
public class AcceptanceNotificationConfig {

    @Bean
    @Primary
    public RecordingNotificationGateway recordingNotificationGateway() {
        return new RecordingNotificationGateway();
    }
}
