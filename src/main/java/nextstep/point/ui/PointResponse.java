package nextstep.point.ui;

import lombok.Getter;
import nextstep.point.domain.Point;

@Getter
public class PointResponse {

    private final Long memberId;
    private final int point;

    public PointResponse(Long memberId, Point point) {
        this(memberId, point.toInt());
    }

    public PointResponse(Long memberId, int point) {
        this.memberId = memberId;
        this.point = point;
    }
}
