package nextstep.member.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nextstep.member.domain.Point;

@Getter
@AllArgsConstructor
public class PointResponse {

    private int point;

    public static PointResponse from(Point point) {
        return new PointResponse(point.value());
    }
}
