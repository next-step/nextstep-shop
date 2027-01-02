package nextstep.coupon.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.member.domain.Grade;
import nextstep.order.domain.CouponPolicy;
import nextstep.order.domain.OrderAmount;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coupon implements CouponPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private int type; // 1: 정액, 2: 정률, 3: 무료 배송, 4: 할인 한도가 있는 정률 (amount = 할인 한도)

    private int amount;

    private int rate;

    public Coupon(String code, int type, int amount, int rate) {
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
    }

    /** 쿠폰 종류에 맞는 할인 정책에 이 등급이 쓸 수 있는지 묻는다. */
    @Override
    public void checkUsableBy(Grade grade) {
        CouponKind.policyOf(type, amount, rate).checkUsableBy(grade);
    }

    /** 쿠폰 종류에 맞는 할인 정책을 주문 금액에 적용한다. */
    @Override
    public OrderAmount applyTo(OrderAmount amount, Grade grade) {
        return CouponKind.policyOf(type, this.amount, rate).applyTo(amount, grade);
    }
}
