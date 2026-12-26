package nextstep.coupon.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.NotFoundException;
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

    /**
     * 쿠폰을 등록한다. 쿠폰 값은 Coupon 주생성자가 확인한다.
     * 쿠폰 종류는 적용 규칙(CouponPolicyFactory)이 아는 종류여야 하고, 코드는 겹치면 안 된다.
     */
    @Transactional
    public String register(String code, int type, int amount, int rate, int maxDiscount) {
        Coupon coupon = new Coupon(code, type, amount, rate, maxDiscount);
        checkKnownType(type);
        checkNewCode(code);
        return couponRepository.save(coupon).getCode();
    }

    private void checkKnownType(int type) {
        if (!couponPolicyFactory.supports(type)) {
            throw new BusinessRuleException("알 수 없는 쿠폰 종류입니다: " + type);
        }
    }

    private void checkNewCode(String code) {
        if (couponRepository.findByCode(code) != null) {
            throw new BusinessRuleException("이미 있는 쿠폰 코드입니다: " + code);
        }
    }

    /** 쿠폰을 조회한다. 없는 코드면 NotFoundException(404)이 난다. */
    public Coupon find(String code) {
        Coupon coupon = couponRepository.findByCode(code);
        if (coupon == null) {
            throw new NotFoundException("존재하지 않는 쿠폰입니다: " + code);
        }
        return coupon;
    }

    /** 쿠폰 코드의 적용 규칙. 코드가 없으면(null) 할인하지 않는 규칙을 돌려준다. 없는 코드면 주문을 거절한다(400). */
    public CouponPolicy findPolicy(String code) {
        if (code == null) {
            return new NoEffectCouponPolicy();
        }
        Coupon coupon = couponRepository.findByCode(code);
        if (coupon == null) {
            throw new BusinessRuleException("존재하지 않는 쿠폰입니다: " + code);
        }
        return couponPolicyFactory.create(coupon);
    }
}
