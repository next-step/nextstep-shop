package nextstep.common.log;

/** 로그에 남기는 개인정보를 가린다. */
public final class Masking {

    private static final int VISIBLE_CARD_DIGITS = 4;

    private Masking() {
    }

    /** 카드 번호는 끝 4자리만 남긴다. 예: "1234-5678-9012-3456" → "****3456" */
    public static String cardNo(String cardNo) {
        if (cardNo == null || cardNo.length() <= VISIBLE_CARD_DIGITS) {
            return "****";
        }
        return "****" + cardNo.substring(cardNo.length() - VISIBLE_CARD_DIGITS);
    }

    /** 이메일은 아이디의 첫 글자와 도메인만 남긴다. 예: "chulsoo@example.com" → "c***@example.com" */
    public static String email(String email) {
        if (email == null || email.indexOf('@') < 1) {
            return "***";
        }
        int at = email.indexOf('@');
        return email.charAt(0) + "***" + email.substring(at);
    }
}
