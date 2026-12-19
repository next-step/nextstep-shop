package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Member;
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

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        OrderLines orderLines = findOrderLines(productIds, quantities);
        OrderAmount orderAmount = new OrderAmount(orderLines.totalPrice()).discountByGrade(member.getGrade());

        if (couponCode != null) {
            Coupon c = couponRepository.findByCode(couponCode);
            if (c.getType() == 1) orderAmount = orderAmount.minus(c.getAmount());
            else if (c.getType() == 2) orderAmount = orderAmount.discountByRate(c.getRate());
            else if (c.getType() == 3) {
                if (member.getGrade().isVip()) throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
                orderAmount = orderAmount.freeShippingFrom(10000);
            }
        }
        orderAmount = orderAmount.addShippingFee(member.getGrade()).discountOnSunday(LocalDate.now(clock));

        int total = orderAmount.amount();
        paymentClient.pay(member.getCardNo(), total);
        orderLines.decreaseStock();
        emailSender.send(member.getEmail(), "주문 완료: " + total);
        return total;
    }

    private OrderLines findOrderLines(List<Long> productIds, List<Integer> quantities) {
        List<OrderLine> orderLines = new ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            Product product = productRepository.findById(productIds.get(i));
            orderLines.add(new OrderLine(product, quantities.get(i)));
        }
        return new OrderLines(orderLines);
    }
}
