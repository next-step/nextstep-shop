package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.domain.Point;
import nextstep.member.infra.MemberRepository;
import nextstep.order.domain.OrderAmount;
import nextstep.order.domain.OrderLine;
import nextstep.order.domain.OrderLines;
import nextstep.order.infra.EmailSender;
import nextstep.order.infra.PaymentClient;
import nextstep.product.domain.Product;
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

    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final Clock clock;
    private final PaymentClient paymentClient;
    private final EmailSender emailSender;

    /** 포인트를 쓰지 않는 주문. */
    public OrderResult order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        return order(memberId, productIds, quantities, couponCode, 0);
    }

    public OrderResult order(
            Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode, int usePoint) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        OrderLines orderLines = findOrderLines(productIds, quantities);
        orderLines.validateStock();
        Point usedPoint = new Point(usePoint);
        OrderAmount orderAmount = calculateAmount(orderLines, member.getGrade(), couponCode, usedPoint);
        int total = orderAmount.amount();
        Point earnedPoint = member.earnedPointOf(orderAmount.earningAmount());

        member.usePoint(usedPoint); // 결제는 되돌릴 수 없어서 포인트를 먼저 뺀다
        paymentClient.pay(member.getCardNo(), total);
        orderLines.decreaseStock();
        member.earnPoint(earnedPoint);
        emailSender.send(member.getEmail(), "주문 완료: " + total);
        return new OrderResult(total, usedPoint.value(), earnedPoint.value());
    }

    private OrderLines findOrderLines(List<Long> productIds, List<Integer> quantities) {
        List<OrderLine> orderLines = new ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            Product product = productRepository.findById(productIds.get(i));
            orderLines.add(new OrderLine(product, quantities.get(i)));
        }
        return new OrderLines(orderLines);
    }

    /** 상품 금액 → 등급 할인 → 쿠폰 → 배송비 → 일요일 할인 → 포인트 사용 순서로 계산한다. 순서가 곧 동작이다. */
    private OrderAmount calculateAmount(OrderLines orderLines, Grade grade, String couponCode, Point usedPoint) {
        OrderAmount orderAmount = new OrderAmount(orderLines.totalPrice());
        orderAmount = orderAmount.discountByGrade(grade);
        orderAmount = applyCoupon(orderAmount, grade, couponCode);
        orderAmount = orderAmount.addShippingFee(grade);
        orderAmount = orderAmount.discountOnSunday(LocalDate.now(clock));
        return orderAmount.usePoint(usedPoint);
    }

    private OrderAmount applyCoupon(OrderAmount orderAmount, Grade grade, String couponCode) {
        if (couponCode == null) {
            return orderAmount;
        }
        Coupon coupon = couponRepository.findByCode(couponCode);
        return coupon.applyTo(orderAmount, grade);
    }
}
