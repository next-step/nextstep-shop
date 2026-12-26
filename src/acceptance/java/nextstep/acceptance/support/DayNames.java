package nextstep.acceptance.support;

import java.time.LocalDate;
import java.util.Map;

/** 시나리오의 요일 이름을 같은 주의 날짜로 바꾼다. */
public final class DayNames {

    private static final Map<String, LocalDate> 날짜들 = Map.of(
            "월요일", LocalDate.of(2026, 6, 15),
            "화요일", LocalDate.of(2026, 6, 16),
            "수요일", LocalDate.of(2026, 6, 17),
            "목요일", LocalDate.of(2026, 6, 18),
            "금요일", LocalDate.of(2026, 6, 19),
            "토요일", LocalDate.of(2026, 6, 20),
            "일요일", LocalDate.of(2026, 6, 21));

    private DayNames() {
    }

    public static LocalDate 날짜(String 요일) {
        LocalDate date = 날짜들.get(요일);
        if (date == null) {
            throw new IllegalArgumentException("알 수 없는 요일: " + 요일);
        }
        return date;
    }
}
