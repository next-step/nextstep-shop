package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.Money;
import nextstep.coupon.application.CouponService;
import nextstep.coupon.domain.CouponPolicy;
import nextstep.member.application.MemberService;
import nextstep.member.domain.Member;
import nextstep.order.domain.Order;
import nextstep.product.application.ProductService;
import nextstep.product.domain.ProductQuantities;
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
    private final NotificationGateway notificationGateway;

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberService.find(memberId);
        ProductQuantities products = productService.findQuantities(productIds, quantities);
        products.checkStocks();
        CouponPolicy couponPolicy = couponService.findPolicy(couponCode);

        Order order = new Order(member.getGrade(), products.totalPrice(), couponPolicy);
        Money total = order.calculateTotal(LocalDate.now(clock));

        paymentGateway.pay(member.getCardNo(), total.won());
        productService.decreaseStocks(products);
        notificationGateway.send(member.getEmail(), "주문 완료: " + total.won());
        return total.won();
    }
}
