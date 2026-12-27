package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.Money;
import nextstep.coupon.application.CouponService;
import nextstep.coupon.domain.CouponPolicy;
import nextstep.member.application.MemberService;
import nextstep.member.domain.Member;
import nextstep.member.domain.PointUsage;
import nextstep.order.domain.Order;
import nextstep.order.domain.OrderPayment;
import nextstep.product.application.ProductService;
import nextstep.product.domain.ProductIdQuantities;
import nextstep.product.domain.ProductQuantities;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** 주문 흐름을 조율한다. 회원, 상품, 쿠폰은 각 도메인의 Service를 거쳐 다룬다. */
@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final MemberService memberService;
    private final ProductService productService;
    private final CouponService couponService;
    private final Clock clock;
    private final PaymentGateway paymentGateway;
    private final ApplicationEventPublisher eventPublisher;

    /** 포인트를 쓰지 않고 주문한다. */
    public OrderPayment order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        return order(memberId, productIds, quantities, couponCode, 0);
    }

    /**
     * 포인트 사용 조건은 재고 차감과 결제 전에 모두 확인한다. 외부 결제는 롤백으로 되돌릴 수 없기 때문이다.
     * 회원 행을 상품 행보다 먼저 잠근다. 잠그는 순서를 고정해서 교착을 막는다.
     */
    public OrderPayment order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode, int usePoint) {
        PointUsage pointUsage = new PointUsage(usePoint);
        Member member = memberService.findWithLock(memberId);
        member.checkUsable(pointUsage);
        ProductQuantities products = productService.findQuantities(new ProductIdQuantities(productIds, quantities));
        products.checkStocks();
        CouponPolicy couponPolicy = couponService.findPolicy(couponCode);

        Order order = new Order(member.getGrade(), products.totalPrice(), couponPolicy);
        OrderPayment payment = order.calculatePayment(LocalDate.now(clock), pointUsage);
        Money total = payment.total();

        // 재고를 먼저 차감한다. 결제가 실패하면 트랜잭션이 롤백되어 재고도 돌아온다.
        productService.decreaseStocks(products);
        paymentGateway.pay(member.getCardNo(), total.won());
        memberService.settlePoints(member, pointUsage, payment.earnedPoint());
        // 메일은 커밋 뒤에 보낸다(OrderCompletedNotification).
        eventPublisher.publishEvent(new OrderCompleted(member.getEmail(), total.won()));
        return payment;
    }
}
