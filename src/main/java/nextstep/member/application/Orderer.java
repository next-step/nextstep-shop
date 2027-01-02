package nextstep.member.application;

import nextstep.member.domain.Grade;

/** 주문자 정보. 회원 컨텍스트가 다른 컨텍스트(주문)에 공개하는 값이다. */
public record Orderer(Grade grade, String cardNo, String email) {
}
