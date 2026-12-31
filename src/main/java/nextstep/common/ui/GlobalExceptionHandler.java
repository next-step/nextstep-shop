package nextstep.common.ui;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule(BusinessRuleException e) {
        return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(e.getMessage()));
    }

    /** Money와 Point는 int 범위를 넘는 계산에서 ArithmeticException을 던진다. 예: 아주 큰 수량을 주문한다. */
    @ExceptionHandler(ArithmeticException.class)
    public ResponseEntity<ErrorResponse> handleOverflow(ArithmeticException e) {
        return ResponseEntity.badRequest().body(new ErrorResponse("금액이나 포인트가 계산할 수 있는 범위를 넘었습니다."));
    }

    /** 요청 바디를 객체로 바꿀 수 없을 때다. 예: 숫자 필드에 문자열을 보낸다. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(new ErrorResponse("요청 바디 형식이 올바르지 않습니다."));
    }
}
