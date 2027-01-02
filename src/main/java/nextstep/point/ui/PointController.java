package nextstep.point.ui;

import lombok.RequiredArgsConstructor;
import nextstep.point.application.PointService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PointController {

    private final PointService pointService;

    @GetMapping("/members/{id}/points")
    public PointResponse find(@PathVariable Long id) {
        return new PointResponse(id, pointService.find(id));
    }
}
