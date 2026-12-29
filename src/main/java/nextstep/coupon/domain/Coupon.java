package nextstep.coupon.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nextstep.common.domain.BusinessRuleException;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Slf4j
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private int type; // CouponType의 번호

    private int amount;

    private int rate;

    private int maxDiscount; // 종류 4에서만 쓴다

    public Coupon(String code, int type, int amount, int rate) {
        this(code, type, amount, rate, 0);
    }

    public Coupon(String code, int type, int amount, int rate, int maxDiscount) {
        requireCode(code);
        CouponType couponType = CouponType.from(type);
        requireNotNegative(amount, "쿠폰 할인 금액은 0원 이상이어야 합니다.");
        requireNotNegative(rate, "쿠폰 할인율은 0% 이상이어야 합니다.");
        requireRateAtMost100(rate);
        requireNotNegative(maxDiscount, "쿠폰 할인 한도는 0원 이상이어야 합니다.");
        requireMaxDiscountForLimitedRate(couponType, maxDiscount);
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
        this.maxDiscount = maxDiscount;
    }

    /**
     * 이 쿠폰의 적용 규칙.
     * 이미 저장된 알 수 없는 종류는 등록 규칙이 생기기 전의 데이터다. 경고를 남기고 할인하지 않는다.
     */
    public CouponPolicy policy() {
        return CouponType.find(type)
                .map(couponType -> couponType.policyOf(amount, rate, maxDiscount))
                .orElseGet(this::unknownTypePolicy);
    }

    private CouponPolicy unknownTypePolicy() {
        log.warn("알 수 없는 종류의 쿠폰입니다. 할인하지 않습니다. 코드={}, 종류={}", code, type);
        return new NoEffectCouponPolicy();
    }

    private static void requireCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BusinessRuleException("쿠폰 코드는 비어 있을 수 없습니다.");
        }
    }

    private static void requireNotNegative(int value, String message) {
        if (value < 0) {
            throw new BusinessRuleException(message);
        }
    }

    private static void requireRateAtMost100(int rate) {
        if (rate > 100) {
            throw new BusinessRuleException("쿠폰 할인율은 100% 이하여야 합니다.");
        }
    }

    private static void requireMaxDiscountForLimitedRate(CouponType type, int maxDiscount) {
        if (type == CouponType.LIMITED_RATE && maxDiscount == 0) {
            throw new BusinessRuleException("할인 한도가 있는 정률 쿠폰은 할인 한도가 1원 이상이어야 합니다.");
        }
    }
}
