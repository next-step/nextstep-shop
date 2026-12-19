package nextstep.fake;

import nextstep.order.infra.PaymentClient;

import java.util.ArrayList;
import java.util.List;

/** 결제를 실제로 호출하지 않고, 요청받은 결제를 기록만 한다. */
public class FakePaymentClient implements PaymentClient {

    private final List<Payment> payments = new ArrayList<>();

    @Override
    public void pay(String cardNo, int amount) {
        payments.add(new Payment(cardNo, amount));
    }

    public List<Payment> payments() {
        return payments;
    }

    public record Payment(String cardNo, int amount) {
    }
}
