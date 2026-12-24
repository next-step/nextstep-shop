package nextstep.coupon.domain;

/** 할인율(%). 불변 값 객체다. */
public record DiscountRate(int percent) {

    /**
     * 금액에서 할인율에 해당하는 금액. 원 단위 미만은 버린다.
     * 큰 금액에서 int 곱셈이 넘치지 않도록 long으로 계산한다. 결과가 int 범위를 넘으면 int 최댓값을 돌려준다.
     */
    public int amountOf(int total) {
        long amount = (long) total * percent / 100;
        return (int) Math.min(amount, Integer.MAX_VALUE);
    }
}
