package nextstep.coupon.domain;

/** 쿠폰이 할인 규칙에 넘기는 값. 종류마다 이 중 필요한 값만 쓴다. */
record DiscountTerms(int amount, int rate, int maxDiscountAmount) {
}
