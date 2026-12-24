package nextstep.coupon.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

    private int type; // 1: 정액, 2: 정률, 3: 무료 배송, 4: 할인 한도가 있는 정률

    private int amount;

    private int rate;

    private int maxDiscount; // 종류 4에서만 쓴다

    public Coupon(String code, int type, int amount, int rate) {
        this(code, type, amount, rate, 0);
    }

    public Coupon(String code, int type, int amount, int rate, int maxDiscount) {
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
        this.maxDiscount = maxDiscount;
    }
}
