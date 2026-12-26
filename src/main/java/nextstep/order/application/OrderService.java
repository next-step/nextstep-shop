package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.Money;
import nextstep.coupon.domain.CouponPolicy;
import nextstep.coupon.domain.NoDiscount;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
import nextstep.order.domain.Order;
import nextstep.order.domain.OrderLine;
import nextstep.order.domain.OrderLines;
import nextstep.point.domain.MemberPoint;
import nextstep.point.domain.Point;
import nextstep.point.domain.PointUsage;
import nextstep.point.infra.MemberPointRepository;
import nextstep.product.infra.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private static final CouponPolicy NO_COUPON = new NoDiscount();

    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final MemberPointRepository memberPointRepository;
    private final PaymentGateway paymentGateway;
    private final MailGateway mailGateway;
    private final Clock clock;

    /**
     * 주문하고 결제 금액, 사용한 포인트, 적립 포인트를 돌려준다.
     * 주문이 완료되면 사용한 포인트를 빼고 적립 포인트를 더한다.
     * 포인트 사용 조건을 어기면 결제 전에 실패하므로 결제·재고·포인트·메일 중 어느 것도 바뀌지 않는다.
     */
    public OrderResult order(OrderCommand command) {
        Member member = memberRepository.findById(command.memberId()).orElseThrow();
        OrderLines orderLines = orderLines(command.productIds(), command.quantities());
        orderLines.checkStock();
        PointUsage pointUsage = new PointUsage(command.usePoint());
        Order order = new Order(member.getGrade(), orderLines, coupon(command.couponCode()), pointUsage);
        LocalDate today = LocalDate.now(clock);
        Money total = order.payment(today);
        Point earnedPoint = order.earnedPoint(today);
        MemberPoint memberPoint = memberPointOf(member);
        memberPoint.use(pointUsage);

        paymentGateway.pay(member.getCardNo(), total.toInt());
        orderLines.decreaseStock();
        memberPoint.earn(earnedPoint);
        memberPointRepository.save(memberPoint);
        mailGateway.send(member.getEmail(), "주문 완료: " + total.toInt());
        return new OrderResult(total, pointUsage.point(), earnedPoint);
    }

    /** 포인트를 쓰지 않는 주문. 결제 금액만 돌려준다. */
    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        return order(new OrderCommand(memberId, productIds, quantities, couponCode)).total().toInt();
    }

    /** 회원의 보유 포인트. 한 번도 적립하지 않은 회원은 0포인트로 시작한다. */
    private MemberPoint memberPointOf(Member member) {
        return memberPointRepository.findByMemberId(member.getId())
                .orElseGet(() -> new MemberPoint(member.getId()));
    }

    /** 쿠폰 코드가 없으면 할인 없음. 등록되지 않은 코드면 null이 되어 결제 금액 계산에서 실패한다(레거시 동작). */
    private CouponPolicy coupon(String couponCode) {
        if (couponCode == null) {
            return NO_COUPON;
        }
        return couponRepository.findByCode(couponCode);
    }

    private OrderLines orderLines(List<Long> productIds, List<Integer> quantities) {
        List<OrderLine> lines = new ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            lines.add(new OrderLine(productRepository.findById(productIds.get(i)), quantities.get(i)));
        }
        return new OrderLines(lines);
    }
}
