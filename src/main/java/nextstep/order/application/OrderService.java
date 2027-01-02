package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.Money;
import nextstep.member.application.MemberService;
import nextstep.member.application.Orderer;
import nextstep.order.domain.Order;
import nextstep.order.domain.OrderLine;
import nextstep.order.domain.OrderLines;
import nextstep.point.application.PointService;
import nextstep.point.domain.Point;
import nextstep.point.domain.PointUsage;
import nextstep.product.application.ProductQuantity;
import nextstep.product.application.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final MemberService memberService;
    private final ProductService productService;
    private final CouponPolicies couponPolicies;
    private final PointService pointService;
    private final PaymentGateway paymentGateway;
    private final MailGateway mailGateway;
    private final Clock clock;

    /**
     * 주문하고 결제 금액, 사용한 포인트, 적립 포인트를 돌려준다.
     * 주문이 완료되면 사용한 포인트를 빼고 적립 포인트를 더한다.
     * 포인트 사용 조건을 어기면 결제 전에 실패하므로 결제·재고·포인트·메일 중 어느 것도 바뀌지 않는다.
     */
    public OrderResult order(OrderCommand command) {
        Orderer orderer = memberService.orderer(command.memberId());
        List<ProductQuantity> items = command.productQuantities();
        OrderLines orderLines = orderLines(items);
        productService.checkStock(items);
        PointUsage pointUsage = new PointUsage(command.usePoint());
        Order order = new Order(orderer.grade(), orderLines, couponPolicies.policyOf(command.couponCode()), pointUsage);
        LocalDate today = LocalDate.now(clock);
        Money total = order.payment(today);
        Point earnedPoint = pointService.earnablePoint(orderer.grade(), order.pointEarnableAmount(today));
        pointService.use(command.memberId(), pointUsage);

        paymentGateway.pay(orderer.cardNo(), total.toInt());
        productService.decreaseStock(items);
        pointService.earn(command.memberId(), earnedPoint);
        mailGateway.send(orderer.email(), "주문 완료: " + total.toInt());
        return new OrderResult(total, pointUsage.point(), earnedPoint);
    }

    /** 포인트를 쓰지 않는 주문. 결제 금액만 돌려준다. */
    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        return order(new OrderCommand(memberId, productIds, quantities, couponCode)).total().toInt();
    }

    /** 상품 컨텍스트에서 가격만 받아 주문 항목을 만든다. */
    private OrderLines orderLines(List<ProductQuantity> items) {
        return new OrderLines(items.stream()
                .map(item -> new OrderLine(productService.priceOf(item.productId()), item.quantity()))
                .toList());
    }
}
