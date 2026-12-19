package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
import nextstep.order.infra.EmailSender;
import nextstep.order.infra.PaymentClient;
import nextstep.product.domain.Product;
import nextstep.product.infra.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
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
        int productTotal = calculateProductTotal(productIds, quantities);   // 할인 전 상품 금액 합계
        int total = applyGradeDiscount(member, productTotal);

        boolean freeShipping = false;
        if (couponCode != null) {
            Coupon c = couponRepository.findByCode(couponCode);
            if (c.getType() == 1) total -= c.getAmount();
            else if (c.getType() == 2) total = total - total * c.getRate() / 100;
            else if (c.getType() == 3) {
                if (member.getGrade().name().equals("VIP")) throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
                freeShipping = productTotal >= 10000;
            }
        }
        total = addShippingFee(member, total, freeShipping);
        total = applySundayDiscount(total);

        paymentClient.pay(member.getCardNo(), total);
        decreaseStock(productIds, quantities);
        emailSender.send(member.getEmail(), "주문 완료: " + total);
        return total;
    }

    private int calculateProductTotal(List<Long> productIds, List<Integer> quantities) {
        int total = 0;
        for (int i = 0; i < productIds.size(); i++) {
            Product p = productRepository.findById(productIds.get(i));
            if (p.getStock() < quantities.get(i)) throw new RuntimeException("재고 부족");
            total += p.getPrice() * quantities.get(i);
        }
        return total;
    }

    private int applyGradeDiscount(Member member, int total) {
        if (member.getGrade().name().equals("VIP")) return (int) (total * 0.9);
        if (member.getGrade().name().equals("GOLD")) return (int) (total * 0.95);
        return total;
    }

    private int addShippingFee(Member member, int total, boolean freeShipping) {
        if (!freeShipping && total < 50000 && !member.getGrade().name().equals("VIP")) return total + 3000;
        return total;
    }

    private int applySundayDiscount(int total) {
        if (LocalDate.now(clock).getDayOfWeek() == DayOfWeek.SUNDAY) return total - 1000;
        return total;
    }

    private void decreaseStock(List<Long> productIds, List<Integer> quantities) {
        for (int i = 0; i < productIds.size(); i++) {
            Product p = productRepository.findById(productIds.get(i));
            p.setStock(p.getStock() - quantities.get(i));
        }
    }
}
