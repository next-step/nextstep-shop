package nextstep.common.domain;

/** 찾는 대상이 없음. 메시지는 사용자에게 그대로 전달된다. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
