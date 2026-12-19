package nextstep.fake;

import nextstep.order.infra.EmailSender;

import java.util.ArrayList;
import java.util.List;

/** 메일을 실제로 보내지 않고, 요청받은 메일을 기록만 한다. */
public class FakeEmailSender implements EmailSender {

    private final List<Email> emails = new ArrayList<>();

    @Override
    public void send(String to, String content) {
        emails.add(new Email(to, content));
    }

    public List<Email> emails() {
        return emails;
    }

    public record Email(String to, String content) {
    }
}
