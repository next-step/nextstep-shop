package nextstep.point.domain;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

/** Point를 정수 컬럼에 저장한다. */
@Converter
public class PointConverter implements AttributeConverter<Point, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Point point) {
        return point.toInt();
    }

    @Override
    public Point convertToEntityAttribute(Integer value) {
        return new Point(value);
    }
}
