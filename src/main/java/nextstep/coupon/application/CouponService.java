package nextstep.coupon.application;

import lombok.RequiredArgsConstructor;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.NoDiscount;
import nextstep.coupon.infra.CouponRepository;
import nextstep.order.application.CouponPolicies;
import nextstep.order.domain.CouponPolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CouponService implements CouponPolicies {

    private static final CouponPolicy NO_COUPON = new NoDiscount();

    private final CouponRepository couponRepository;

    @Transactional
    public String register(String code, int type, int amount, int rate) {
        return couponRepository.save(new Coupon(code, type, amount, rate)).getCode();
    }

    public Coupon find(String code) {
        return couponRepository.findByCode(code);
    }

    /** 쿠폰 코드가 null이면 할인 없음. 등록되지 않은 코드면 null이다(레거시 동작: 주문할 때 NullPointerException). */
    @Override
    public CouponPolicy policyOf(String couponCode) {
        if (couponCode == null) {
            return NO_COUPON;
        }
        return couponRepository.findByCode(couponCode);
    }
}
