package nextstep.order.ui;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class OrderRequest {

    private Long memberId;
    private List<Long> productIds;
    private List<Integer> quantities;
    private String couponCode;
    /** 사용할 포인트. 보내지 않으면 0이다. */
    private int usePoint;
}
