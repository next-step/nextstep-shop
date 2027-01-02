package nextstep.order.application;

import nextstep.product.application.ProductQuantity;

import java.util.List;
import java.util.stream.IntStream;

/** 주문 요청. 쿠폰 코드가 null이면 쿠폰 없이 주문한다. 사용할 포인트가 0이면 포인트를 쓰지 않는다. */
public record OrderCommand(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode,
                           int usePoint) {

    /** 포인트를 쓰지 않는 주문. */
    public OrderCommand(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        this(memberId, productIds, quantities, couponCode, 0);
    }

    /** 주문할 상품과 수량. 같은 순서의 상품 ID와 수량을 짝짓는다. */
    public List<ProductQuantity> productQuantities() {
        return IntStream.range(0, productIds.size())
                .mapToObj(i -> new ProductQuantity(productIds.get(i), quantities.get(i)))
                .toList();
    }
}
