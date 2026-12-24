package nextstep.order.domain;

/**
 * 주문 금액 계산 중간 결과. 불변 값 객체다.
 * originalTotal: 할인 전 상품 금액 합계, total: 현재까지 계산된 결제 금액,
 * freeShipping: 무료 배송 쿠폰으로 배송비가 면제됐는지 여부
 */
public record OrderPricing(int originalTotal, int total, boolean freeShipping) {

    /**
     * 현재 금액을 넘는 할인은 현재 금액까지만 적용한다. 결제 금액은 0원 미만이 되지 않는다.
     * 음수 할인은 결제 금액을 늘리므로 거부한다.
     */
    public OrderPricing discount(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("할인 금액은 0원 이상이어야 합니다: " + amount);
        }
        return new OrderPricing(originalTotal, total - Math.min(amount, total), freeShipping);
    }

    /**
     * 현재 금액의 비율에 해당하는 금액. 원 단위 미만은 버린다.
     * 큰 금액에서 int 곱셈이 넘치지 않도록 long으로 계산한다. 결과가 int 범위를 넘으면 int 최댓값을 돌려준다.
     */
    public int rateOf(int rate) {
        long amount = (long) total * rate / 100;
        return (int) Math.min(amount, Integer.MAX_VALUE);
    }

    public OrderPricing addFee(int fee) {
        return new OrderPricing(originalTotal, total + fee, freeShipping);
    }

    public OrderPricing markFreeShipping() {
        return new OrderPricing(originalTotal, total, true);
    }
}
