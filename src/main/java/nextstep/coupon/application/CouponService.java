package nextstep.coupon.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.CouponPolicy;
import nextstep.coupon.domain.CouponPolicyFactory;
import nextstep.coupon.domain.NoEffectCouponPolicy;
import nextstep.coupon.infra.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponPolicyFactory couponPolicyFactory = new CouponPolicyFactory();

    @Transactional
    public String register(String code, int type, int amount, int rate, int maxDiscount) {
        return couponRepository.save(new Coupon(code, type, amount, rate, maxDiscount)).getCode();
    }

    public Coupon find(String code) {
        return couponRepository.findByCode(code);
    }

    /** 쿠폰 코드의 적용 규칙. 코드가 없으면(null) 할인하지 않는 규칙을 돌려준다. 없는 코드면 거절한다. */
    public CouponPolicy findPolicy(String code) {
        if (code == null) {
            return new NoEffectCouponPolicy();
        }
        Coupon coupon = find(code);
        if (coupon == null) {
            throw new BusinessRuleException("존재하지 않는 쿠폰입니다: " + code);
        }
        return couponPolicyFactory.create(coupon);
    }
}
