package nextstep.acceptance.support;

import nextstep.order.application.NotificationGateway;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** 인수 테스트에서 실제 메일 대신 보낸 내용을 기록한다. 동시 주문 시나리오를 위해 스레드에 안전한 목록을 쓴다. */
public class RecordingNotificationGateway implements NotificationGateway {

    private final List<String> contents = new CopyOnWriteArrayList<>();

    @Override
    public void send(String to, String content) {
        contents.add(content);
    }

    public List<String> contents() {
        return List.copyOf(contents);
    }

    public void clear() {
        contents.clear();
    }
}
