package nextstep.coupon.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.common.domain.BusinessRuleException;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coupon {

    private static final int LIMITED_RATE = 4;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private int type; // 1: 정액, 2: 정률, 3: 무료 배송, 4: 할인 한도가 있는 정률

    private int amount;

    private int rate;

    private int maxDiscount; // 종류 4에서만 쓴다

    public Coupon(String code, int type, int amount, int rate) {
        this(code, type, amount, rate, 0);
    }

    public Coupon(String code, int type, int amount, int rate, int maxDiscount) {
        requireCode(code);
        requireNotNegative(amount, "쿠폰 할인 금액은 0원 이상이어야 합니다.");
        requireNotNegative(rate, "쿠폰 할인율은 0% 이상이어야 합니다.");
        requireNotNegative(maxDiscount, "쿠폰 할인 한도는 0원 이상이어야 합니다.");
        requireMaxDiscountForLimitedRate(type, maxDiscount);
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
        this.maxDiscount = maxDiscount;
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

    private static void requireMaxDiscountForLimitedRate(int type, int maxDiscount) {
        if (type == LIMITED_RATE && maxDiscount == 0) {
            throw new BusinessRuleException("할인 한도가 있는 정률 쿠폰은 할인 한도가 1원 이상이어야 합니다.");
        }
    }
}
