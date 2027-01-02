package nextstep.order.domain;

import nextstep.common.domain.Money;

/**
 * 주문의 배송 상태. 상태마다 붙는 배송비가 정해져 있어 무료 배송인데 배송비가 있는 조합은 만들 수 없다.
 * 아직 정하지 않음 → 무료 배송(쿠폰) 또는 배송비 부과(배송비 단계)로만 바뀐다.
 */
public enum Shipping {
    UNDECIDED(Money.ZERO),
    FREE(Money.ZERO),
    CHARGED(new Money(3_000));

    private final Money fee;

    Shipping(Money fee) {
        this.fee = fee;
    }

    public Money fee() {
        return fee;
    }

    /** 배송비를 면제한다. 배송비를 이미 붙였다면 면제할 수 없다. */
    public Shipping exempt() {
        if (this == CHARGED) {
            throw new IllegalStateException("배송비를 붙인 뒤에는 무료 배송으로 바꿀 수 없습니다.");
        }
        return FREE;
    }

    /** 아직 무료 배송도, 배송비 부과도 정하지 않았는지. */
    public boolean isUndecided() {
        return this == UNDECIDED;
    }
}
