package nextstep.coupon.domain;

import lombok.Getter;
import nextstep.common.domain.BusinessRuleException;
import nextstep.member.domain.Grade;
import nextstep.order.domain.OrderAmount;

import java.util.Arrays;

/** 쿠폰 종류. 종류마다 할인 방식이 다르다. 코드 값은 coupon.type 컬럼에 그대로 저장된다. */
@Getter
public enum CouponType {

    FIXED_AMOUNT(1) {
        @Override
        public void validate(int amount, int rate, int discountLimit) {
            requirePresent("할인 금액", amount);
            requireAbsent("할인율", rate);
            requireAbsent("할인 한도", discountLimit);
        }

        @Override
        OrderAmount applyTo(OrderAmount amount, Coupon coupon, Grade grade) {
            return amount.discount(coupon.getAmount());
        }
    },

    RATE(2) {
        @Override
        public void validate(int amount, int rate, int discountLimit) {
            requireAbsent("할인 금액", amount);
            requireRate(rate);
            requireAbsent("할인 한도", discountLimit);
        }

        @Override
        OrderAmount applyTo(OrderAmount amount, Coupon coupon, Grade grade) {
            return amount.discountRate(coupon.getRate());
        }
    },

    RATE_WITH_LIMIT(4) {
        @Override
        public void validate(int amount, int rate, int discountLimit) {
            requireAbsent("할인 금액", amount);
            requireRate(rate);
            requirePresent("할인 한도", discountLimit);
        }

        @Override
        OrderAmount applyTo(OrderAmount amount, Coupon coupon, Grade grade) {
            return amount.discountRateUpTo(coupon.getRate(), coupon.getDiscountLimit());
        }
    },

    FREE_SHIPPING(3) {
        @Override
        public void validate(int amount, int rate, int discountLimit) {
            requireAbsent("할인 금액", amount);
            requireAbsent("할인율", rate);
            requireAbsent("할인 한도", discountLimit);
        }

        @Override
        OrderAmount applyTo(OrderAmount amount, Coupon coupon, Grade grade) {
            if (grade.hasFreeShipping()) {
                throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
            }
            return amount.applyFreeShipping(MINIMUM_PRODUCT_TOTAL);
        }
    };

    /** 무료 배송 쿠폰이 먹히는 최소 상품 금액. */
    private static final int MINIMUM_PRODUCT_TOTAL = 10_000;

    private static final int MAX_RATE = 100;

    private final int code;

    CouponType(int code) {
        this.code = code;
    }

    abstract OrderAmount applyTo(OrderAmount amount, Coupon coupon, Grade grade);

    /** 이 종류가 쓰지 않는 값이 들어오면 거절한다. */
    public abstract void validate(int amount, int rate, int discountLimit);

    void requireRate(int rate) {
        requirePresent("할인율", rate);
        if (rate > MAX_RATE) {
            throw new IllegalArgumentException("할인율은 " + MAX_RATE + "%를 넘을 수 없다: " + rate);
        }
    }

    void requirePresent(String field, int value) {
        if (value <= 0) {
            throw new IllegalArgumentException(name() + " 쿠폰은 " + field + "이(가) 있어야 한다: " + value);
        }
    }

    void requireAbsent(String field, int value) {
        if (value != 0) {
            throw new IllegalArgumentException(name() + " 쿠폰은 " + field + "을(를) 가질 수 없다: " + value);
        }
    }

    public static CouponType from(int code) {
        return Arrays.stream(values())
                .filter(type -> type.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("알 수 없는 쿠폰 종류다: " + code));
    }
}
