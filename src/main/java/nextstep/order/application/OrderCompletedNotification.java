package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nextstep.common.log.Masking;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** 주문이 커밋된 뒤에 주문 완료 메일을 보낸다. 메일이 실패해도 완료된 주문은 그대로 둔다. */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCompletedNotification {

    private final NotificationGateway notificationGateway;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCompleted(OrderCompleted event) {
        try {
            notificationGateway.send(event.email(), "주문 완료: " + event.total());
        } catch (RuntimeException e) {
            log.warn("주문 완료 메일 발송에 실패했습니다. 받는사람={}", Masking.email(event.email()), e);
        }
    }
}
