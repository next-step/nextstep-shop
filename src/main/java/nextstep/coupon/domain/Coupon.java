package nextstep.coupon.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private int type; // 종류 코드. 코드별 할인 규칙은 CouponType에 있다

    private int amount;

    private int rate;

    private int maxDiscountAmount; // 할인 한도. 한도가 있는 정률 쿠폰만 쓴다

    public Coupon(String code, int type, int amount, int rate) {
        this(code, type, amount, rate, 0);
    }

    public Coupon(String code, int type, int amount, int rate, int maxDiscountAmount) {
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
        this.maxDiscountAmount = maxDiscountAmount;
    }

    /** 할인 전 상품 금액으로 바로 적용한다. */
    public OrderAmount applyTo(int productTotal, Grade grade) {
        return applyTo(new OrderAmount(productTotal), grade);
    }

    public OrderAmount applyTo(OrderAmount orderAmount, Grade grade) {
        CouponPolicy policy = CouponType.policyOf(type, new DiscountTerms(amount, rate, maxDiscountAmount));
        return policy.apply(orderAmount, grade);
    }
}
