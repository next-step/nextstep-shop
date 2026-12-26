package nextstep.order.application;

import java.util.List;

/** 주문 요청. 쿠폰 코드가 null이면 쿠폰 없이 주문한다. 사용할 포인트가 0이면 포인트를 쓰지 않는다. */
public record OrderCommand(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode,
                           int usePoint) {

    /** 포인트를 쓰지 않는 주문. */
    public OrderCommand(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        this(memberId, productIds, quantities, couponCode, 0);
    }
}
