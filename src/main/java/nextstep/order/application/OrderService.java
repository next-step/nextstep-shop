package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
import nextstep.coupon.domain.CouponPolicy;
import nextstep.coupon.domain.CouponPolicyFactory;
import nextstep.coupon.domain.NoEffectCouponPolicy;
import nextstep.order.domain.Order;
import nextstep.product.domain.Product;
import nextstep.product.domain.ProductQuantities;
import nextstep.product.domain.ProductQuantity;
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
    private final PaymentGateway paymentGateway;
    private final NotificationGateway notificationGateway;
    private final CouponPolicyFactory couponPolicyFactory = new CouponPolicyFactory();

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        ProductQuantities products = loadProducts(productIds, quantities);
        products.checkStocks();
        CouponPolicy couponPolicy = resolveCouponPolicy(couponCode);

        Order order = new Order(member.getGrade(), products.totalPrice(), couponPolicy);
        int total = order.calculateTotal(LocalDate.now(clock));

        paymentGateway.pay(member.getCardNo(), total);
        products.decreaseStocks();
        notificationGateway.send(member.getEmail(), "주문 완료: " + total);
        return total;
    }

    private ProductQuantities loadProducts(List<Long> productIds, List<Integer> quantities) {
        List<ProductQuantity> lines = new ArrayList<>(productIds.size());
        for (int i = 0; i < productIds.size(); i++) {
            Product product = productRepository.findById(productIds.get(i));
            lines.add(new ProductQuantity(product, quantities.get(i)));
        }
        return new ProductQuantities(lines);
    }

    private CouponPolicy resolveCouponPolicy(String couponCode) {
        if (couponCode == null) {
            return new NoEffectCouponPolicy();
        }
        return couponPolicyFactory.create(couponRepository.findByCode(couponCode));
    }
}
