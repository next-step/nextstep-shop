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

    /** 원시값을 값 객체로 바꿔 주생성자에 넘긴다. 값마다의 검증은 각 값 객체가 맡는다. */
    public Coupon(String code, int type, int amount, int rate, int maxDiscount) {
        this(new CouponCode(code), CouponType.from(type),
                new CouponAmount(amount), new DiscountRate(rate), new DiscountLimit(maxDiscount));
    }

    /** 주생성자. 값 하나로는 판단할 수 없는 규칙(종류와 할인 한도의 관계)만 확인한다. */
    public Coupon(CouponCode code, CouponType type, CouponAmount amount, DiscountRate rate, DiscountLimit maxDiscount) {
        requireMaxDiscountForLimitedRate(type, maxDiscount);
        this.code = code.value();
        this.type = type.code();
        this.amount = amount.won();
        this.rate = rate.percent();
        this.maxDiscount = maxDiscount.won();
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

    private static void requireMaxDiscountForLimitedRate(CouponType type, DiscountLimit maxDiscount) {
        if (type == CouponType.LIMITED_RATE && maxDiscount.isNone()) {
            throw new BusinessRuleException("할인 한도가 있는 정률 쿠폰은 할인 한도가 1원 이상이어야 합니다.");
        }
    }
}
