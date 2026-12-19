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

    public Coupon(String code, int type, int amount, int rate) {
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
    }

    public OrderAmount applyTo(OrderAmount orderAmount, Grade grade) {
        CouponPolicy policy = CouponType.policyOf(type, amount, rate);
        return policy.apply(orderAmount, grade);
    }
}
