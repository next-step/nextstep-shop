package nextstep.order.application;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.NotFoundException;
import nextstep.coupon.application.CouponService;
import nextstep.common.domain.Money;
import nextstep.coupon.domain.Coupon;
import nextstep.fake.FakeCouponRepository;
import nextstep.fake.FakeMemberRepository;
import nextstep.fake.FakeProductRepository;
import nextstep.fake.SpyNotificationGateway;
import nextstep.fake.SpyPaymentGateway;
import nextstep.member.application.MemberService;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.domain.Point;
import nextstep.order.domain.OrderPayment;
import nextstep.product.application.ProductService;
import nextstep.product.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static nextstep.fixture.MemberBuilder.aMember;
import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 레거시 OrderService의 현재 동작을 고정하는 테스트(특성 테스트).
 * 기대값은 리팩터링이 끝날 때까지 고치지 않는다. 고치고 싶어지면 동작이 바뀐 것이다.
 */
class OrderServiceTest {

    private static final LocalDate WEEKDAY = LocalDate.of(2026, 12, 14);  // 월요일
    private static final LocalDate SUNDAY = LocalDate.of(2026, 12, 13);   // 일요일

    private final FakeMemberRepository memberRepository = new FakeMemberRepository();
    private final FakeProductRepository productRepository = new FakeProductRepository();
    private final FakeCouponRepository couponRepository = new FakeCouponRepository();
    private final SpyPaymentGateway paymentGateway = new SpyPaymentGateway();
    private final SpyNotificationGateway notificationGateway = new SpyNotificationGateway();
    private final OrderService orderService = orderServiceOn(WEEKDAY);

    @Test
    void 골드_회원은_상품_금액에서_5퍼센트_할인된_금액을_결제한다() {
        // given
        Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
        Product product = productRepository.save(aProduct().name("코트").price(60_000).build());

        // when
        int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null, 0).total().won();

        // then
        // 60,000 × 0.95 = 57,000. 50,000원 이상이라 배송비 없음
        assertThat(orderMoney).isEqualTo(57_000);
        // 결제·메일 발송은 대역(Spy)으로 기록해 아래 테스트에서 확인한다.
    }

    // ---- 재고 ----

    @Test
    void 재고가_부족하면_재고_부족_예외가_나고_결제와_알림과_재고_차감이_일어나지_않는다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 1);

        assertThatThrownBy(() -> 주문한다(orderService, member, shirt, 2, null))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("재고가 부족합니다.");

        assertThat(paymentGateway.payments()).isEmpty();
        assertThat(notificationGateway.notifications()).isEmpty();
        assertThat(재고(shirt)).isEqualTo(1);
    }

    @Test
    void 재고와_같은_수량을_주문하면_재고가_0이_된다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 2);

        int orderMoney = 주문한다(orderService, member, shirt, 2, null);

        assertThat(orderMoney).isEqualTo(23_000);   // 20,000 + 배송비 3,000
        assertThat(재고(shirt)).isEqualTo(0);
    }

    @Test
    void 여러_상품의_금액을_합산하고_각각의_재고를_차감한다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 100);
        Product coat = 상품("코트", 20_000, 5);

        int orderMoney = orderService.order(member.getId(),
                List.of(shirt.getId(), coat.getId()), List.of(2, 1), null, 0).total().won();

        assertThat(orderMoney).isEqualTo(43_000);   // 40,000 + 배송비 3,000
        assertThat(재고(shirt)).isEqualTo(98);
        assertThat(재고(coat)).isEqualTo(4);
    }

    @Test
    void 같은_상품을_두_번_담으면_거절되고_재고는_줄지_않는다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 5);

        assertThatThrownBy(() -> orderService.order(member.getId(),
                List.of(shirt.getId(), shirt.getId()), List.of(3, 4), null, 0))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("같은 상품을 여러 줄로 주문할 수 없습니다.");

        assertThat(재고(shirt)).isEqualTo(5);
        assertThat(paymentGateway.payments()).isEmpty();
    }

    @Test
    void 여러_상품_중_하나라도_재고가_부족하면_다른_상품의_재고도_차감되지_않는다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 10);
        Product coat = 상품("코트", 20_000, 1);

        assertThatThrownBy(() -> orderService.order(
                member.getId(), List.of(shirt.getId(), coat.getId()), List.of(2, 2), null, 0))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("재고가 부족합니다.");

        assertThat(재고(shirt)).isEqualTo(10);
        assertThat(재고(coat)).isEqualTo(1);
        assertThat(paymentGateway.payments()).isEmpty();
        assertThat(notificationGateway.notifications()).isEmpty();
    }

    // ---- 등급 할인 ----

    @Test
    void 일반_회원은_할인_없이_상품_금액에_배송비를_더한다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 100);

        assertThat(주문한다(orderService, member, shirt, 1, null)).isEqualTo(13_000);
    }

    @Test
    void 골드_회원은_10001원에서_5퍼센트를_뺀_금액을_정수로_내림한다() {
        Member member = 회원(Grade.GOLD);
        Product bag = 상품("가방", 10_001, 100);

        // 10,001 × 0.95 = 9,500.95 → 9,500, 배송비 3,000
        assertThat(주문한다(orderService, member, bag, 1, null)).isEqualTo(12_500);
    }

    @Test
    void VIP_회원은_10퍼센트_할인된다() {
        Member vip = 회원(Grade.VIP);
        Product coat = 상품("코트", 60_000, 100);

        assertThat(주문한다(orderService, vip, coat, 1, null)).isEqualTo(54_000);
    }

    @Test
    void VIP_회원은_배송비를_내지_않는다() {
        Member vip = 회원(Grade.VIP);
        Product shirt = 상품("셔츠", 10_000, 100);

        assertThat(주문한다(orderService, vip, shirt, 1, null)).isEqualTo(9_000);   // 배송비 없음
    }

    // ---- 배송비 경계 ----

    @Test
    void 할인_후_금액이_49999원이면_배송비_3000원을_더한다() {
        Member member = 회원(Grade.NORMAL);
        Product jacket = 상품("재킷", 49_999, 100);

        assertThat(주문한다(orderService, member, jacket, 1, null)).isEqualTo(52_999);
    }

    @Test
    void 할인_후_금액이_50000원이면_배송비가_없다() {
        Member member = 회원(Grade.NORMAL);
        Product jacket = 상품("재킷", 50_000, 100);

        assertThat(주문한다(orderService, member, jacket, 1, null)).isEqualTo(50_000);
    }

    @Test
    void 원금이_50000원이어도_등급_할인_후_50000원_미만이면_배송비_3000원을_더한다() {
        Member gold = 회원(Grade.GOLD);
        Product jacket = 상품("재킷", 50_000, 100);

        // 50,000 × 0.95 = 47,500 < 50,000 → 배송비 3,000 = 50,500
        assertThat(주문한다(orderService, gold, jacket, 1, null)).isEqualTo(50_500);
    }

    // ---- 쿠폰 ----

    @Test
    void 정액_쿠폰은_등급_할인_후_금액에서_뺀다() {
        Member gold = 회원(Grade.GOLD);
        Product coat = 상품("코트", 60_000, 100);
        couponRepository.save(aCoupon().code("WELCOME3000").fixedAmount(3_000).build());

        // 60,000 × 0.95 = 57,000 - 3,000 = 54,000, 배송비 없음
        assertThat(주문한다(orderService, gold, coat, 1, "WELCOME3000")).isEqualTo(54_000);
    }

    @Test
    void 정액_쿠폰이_상품_금액보다_크면_상품_금액만큼만_할인한다() {
        Member member = 회원(Grade.NORMAL);
        Product pen = 상품("볼펜", 500, 100);
        couponRepository.save(aCoupon().code("BIG").fixedAmount(5_000).build());

        // 할인은 500원까지만 → 0, 배송비 3,000
        assertThat(주문한다(orderService, member, pen, 1, "BIG")).isEqualTo(3_000);
        assertThat(paymentGateway.payments())
                .containsExactly(new SpyPaymentGateway.Payment(member.getCardNo(), 3_000));
    }

    @Test
    void 정률_쿠폰은_등급_할인_후_금액에_적용한다() {
        Member vip = 회원(Grade.VIP);
        Product shirt = 상품("셔츠", 10_000, 100);
        couponRepository.save(aCoupon().code("TEN").rate(10).build());

        // 10,000 × 0.9 = 9,000 → 9,000 - 900 = 8,100, VIP라 배송비 없음
        assertThat(주문한다(orderService, vip, shirt, 1, "TEN")).isEqualTo(8_100);
    }

    @Test
    void 정률_쿠폰_할인액은_정수_나눗셈으로_내림한다() {
        Member member = 회원(Grade.NORMAL);
        Product socks = 상품("양말", 1_005, 100);
        couponRepository.save(aCoupon().code("TEN").rate(10).build());

        // 할인액 = 10,050 / 100 = 100 (100.5를 내림) → 905, 배송비 3,000
        assertThat(주문한다(orderService, member, socks, 1, "TEN")).isEqualTo(3_905);
    }

    @Test
    void 무료_배송_쿠폰은_할인_전_금액이_1만원_이상이면_배송비를_면제한다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 100);
        couponRepository.save(aCoupon().code("FREESHIP").freeShipping().build());

        assertThat(주문한다(orderService, member, shirt, 1, "FREESHIP")).isEqualTo(10_000);
    }

    @Test
    void 무료_배송_쿠폰도_할인_전_금액이_1만원_미만이면_배송비를_낸다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 9_999, 100);
        couponRepository.save(aCoupon().code("FREESHIP").freeShipping().build());

        assertThat(주문한다(orderService, member, shirt, 1, "FREESHIP")).isEqualTo(12_999);
    }

    @Test
    void 무료_배송_쿠폰_기준은_등급_할인_전_금액이다() {
        Member gold = 회원(Grade.GOLD);
        Product shirt = 상품("셔츠", 10_000, 100);
        couponRepository.save(aCoupon().code("FREESHIP").freeShipping().build());

        // 할인 전 10,000원이라 면제. 할인 후 9,500원이어도 배송비 없음
        assertThat(주문한다(orderService, gold, shirt, 1, "FREESHIP")).isEqualTo(9_500);
    }

    @Test
    void VIP_회원은_무료_배송_쿠폰을_쓰면_거절되고_아무_처리도_하지_않는다() {
        Member vip = 회원(Grade.VIP);
        Product shirt = 상품("셔츠", 10_000, 100);
        couponRepository.save(aCoupon().code("FREESHIP").freeShipping().build());

        assertThatThrownBy(() -> 주문한다(orderService, vip, shirt, 1, "FREESHIP"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");

        assertThat(paymentGateway.payments()).isEmpty();
        assertThat(notificationGateway.notifications()).isEmpty();
        assertThat(재고(shirt)).isEqualTo(100);
    }

    @Test
    void 알_수_없는_쿠폰_종류는_할인_없이_배송비만_계산한다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 100);
        Coupon etc = new Coupon("ETC", 1, 0, 0, 0);
        ReflectionTestUtils.setField(etc, "type", 9);  // 등록 규칙이 생기기 전에 저장된 데이터
        couponRepository.save(etc);

        assertThat(주문한다(orderService, member, shirt, 1, "ETC")).isEqualTo(13_000);
    }

    @Test
    void 없는_쿠폰_코드면_거절되고_결제되지_않는다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 100);

        assertThatThrownBy(() -> 주문한다(orderService, member, shirt, 1, "NONE"))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("존재하지 않는 쿠폰입니다: NONE");

        assertThat(paymentGateway.payments()).isEmpty();
        assertThat(재고(shirt)).isEqualTo(100);
    }

    // ---- 일요일 할인 ----

    @Test
    void 일요일에는_배송비를_더한_뒤_1000원을_뺀다() {
        OrderService sundayService = orderServiceOn(SUNDAY);
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 100);

        // 10,000 + 배송비 3,000 - 일요일 할인 1,000 = 12,000
        assertThat(주문한다(sundayService, member, shirt, 1, null)).isEqualTo(12_000);
    }

    @Test
    void 일요일에_할인_후_정확히_50000원이면_배송비_없이_1000원만_할인된다() {
        OrderService sundayService = orderServiceOn(SUNDAY);
        Member member = 회원(Grade.NORMAL);
        Product jacket = 상품("재킷", 50_000, 100);

        // 배송비 판단(50,000 → 0원) 후 일요일 할인(-1,000) = 49,000
        assertThat(주문한다(sundayService, member, jacket, 1, null)).isEqualTo(49_000);
    }

    // ---- 회원 ----

    @Test
    void 없는_회원이면_NotFoundException이_나고_재고가_줄지_않는다() {
        Product shirt = 상품("셔츠", 10_000, 100);

        assertThatThrownBy(() -> orderService.order(999L, List.of(shirt.getId()), List.of(1), null, 0))
                .isExactlyInstanceOf(NotFoundException.class)
                .hasMessage("존재하지 않는 회원입니다: 999");

        assertThat(재고(shirt)).isEqualTo(100);
        assertThat(paymentGateway.payments()).isEmpty();
    }

    @Test
    void 회원_ID가_없으면_거절되고_재고가_줄지_않는다() {
        Product shirt = 상품("셔츠", 10_000, 100);

        assertThatThrownBy(() -> orderService.order(null, List.of(shirt.getId()), List.of(1), null, 0))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("회원 ID가 필요합니다.");

        assertThat(재고(shirt)).isEqualTo(100);
        assertThat(paymentGateway.payments()).isEmpty();
    }

    // ---- 외부 호출 ----

    @Test
    void 결제는_쿠폰_적용_후_최종_금액과_회원_카드번호로_한_번_한다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 100);

        주문한다(orderService, member, shirt, 1, null);

        assertThat(paymentGateway.payments())
                .containsExactly(new SpyPaymentGateway.Payment(member.getCardNo(), 13_000));
    }

    @Test
    void 주문_완료_알림은_회원_이메일로_최종_금액을_보낸다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 100);

        주문한다(orderService, member, shirt, 1, null);

        assertThat(notificationGateway.notifications())
                .containsExactly(new SpyNotificationGateway.Notification(member.getEmail(), "주문 완료: 13000"));
    }

    @Test
    void 재고는_결제보다_먼저_차감한다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 10);
        List<Integer> 결제_시점_재고 = new ArrayList<>();
        OrderService service = orderServiceWith(
                (cardNo, amount) -> 결제_시점_재고.add(재고(shirt)), notificationGateway);

        주문한다(service, member, shirt, 1, null);

        assertThat(결제_시점_재고).containsExactly(9);
    }

    @Test
    void 포인트는_결제보다_먼저_정산한다() {
        Member member = memberRepository.save(aMember().point(5_000).build());
        Product shirt = 상품("셔츠", 30_000, 10);
        List<Point> 결제_시점_포인트 = new ArrayList<>();
        OrderService service = orderServiceWith(
                (cardNo, amount) -> 결제_시점_포인트.add(보유_포인트(member)), notificationGateway);

        service.order(member.getId(), List.of(shirt.getId()), List.of(1), null, 1_000);

        assertThat(결제_시점_포인트).doesNotContain(new Point(5_000));
    }

    @Test
    void 결제가_실패하면_예외가_나고_알림을_보내지_않는다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 10);
        OrderService service = orderServiceWith((cardNo, amount) -> {
            throw new IllegalStateException("결제 실패");
        }, notificationGateway);

        assertThatThrownBy(() -> 주문한다(service, member, shirt, 1, null))
                .isInstanceOf(IllegalStateException.class);

        assertThat(notificationGateway.notifications()).isEmpty();
    }

    @Test
    void 알림이_실패해도_주문은_완료된다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 10_000, 10);
        OrderService service = orderServiceWith(paymentGateway, (to, content) -> {
            throw new IllegalStateException("메일 서버 장애");
        });

        int total = 주문한다(service, member, shirt, 1, null);

        assertThat(total).isEqualTo(13_000);
        assertThat(paymentGateway.payments()).hasSize(1);
    }

    // ---- 포인트 ----

    @Test
    void 포인트를_사용하면_결제_금액에서_빼고_보유_포인트에서_사용분을_빼고_적립분을_더한다() {
        Member gold = memberRepository.save(aMember().grade(Grade.GOLD).point(10_000).build());
        Product coat = 상품("코트", 60_000, 100);

        OrderPayment payment = orderService.order(gold.getId(), List.of(coat.getId()), List.of(1), null, 5_000);

        assertThat(payment).isEqualTo(new OrderPayment(new Money(52_000), new Point(5_000), new Point(1_040)));
        assertThat(paymentGateway.payments())
                .containsExactly(new SpyPaymentGateway.Payment(gold.getCardNo(), 52_000));
        assertThat(보유_포인트(gold)).isEqualTo(new Point(6_040));
    }

    @Test
    void 포인트를_쓰지_않아도_적립한다() {
        Member member = 회원(Grade.NORMAL);
        Product shirt = 상품("셔츠", 30_000, 100);

        주문한다(orderService, member, shirt, 1, null);

        assertThat(보유_포인트(member)).isEqualTo(new Point(300));
    }

    @Test
    void 보유_포인트보다_많이_쓰면_거절되고_재고_결제_포인트_알림이_바뀌지_않는다() {
        Member member = memberRepository.save(aMember().point(2_000).build());
        Product shirt = 상품("셔츠", 30_000, 100);

        assertThatThrownBy(() -> orderService.order(member.getId(), List.of(shirt.getId()), List.of(1), null, 3_000))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("보유 포인트보다 많이 사용할 수 없습니다.");

        아무것도_바뀌지_않았다(member, 2_000, shirt, 100);
    }

    @Test
    void 포인트를_100포인트_단위로_쓰지_않으면_거절되고_아무것도_바뀌지_않는다() {
        Member member = memberRepository.save(aMember().point(2_000).build());
        Product shirt = 상품("셔츠", 30_000, 100);

        assertThatThrownBy(() -> orderService.order(member.getId(), List.of(shirt.getId()), List.of(1), null, 150))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("포인트는 100포인트 단위로 사용할 수 있습니다.");

        아무것도_바뀌지_않았다(member, 2_000, shirt, 100);
    }

    @Test
    void 결제_금액보다_많은_포인트를_쓰면_거절되고_아무것도_바뀌지_않는다() {
        Member member = memberRepository.save(aMember().point(5_000).build());
        Product pen = 상품("볼펜", 1_000, 100);

        assertThatThrownBy(() -> orderService.order(member.getId(), List.of(pen.getId()), List.of(1), null, 4_100))
                .isExactlyInstanceOf(BusinessRuleException.class)
                .hasMessage("결제 금액보다 많은 포인트를 사용할 수 없습니다.");

        아무것도_바뀌지_않았다(member, 5_000, pen, 100);
    }

    // ---- 헬퍼 ----

    private void 아무것도_바뀌지_않았다(Member member, int point, Product product, int stock) {
        assertThat(보유_포인트(member)).isEqualTo(new Point(point));
        assertThat(재고(product)).isEqualTo(stock);
        assertThat(paymentGateway.payments()).isEmpty();
        assertThat(notificationGateway.notifications()).isEmpty();
    }

    private Point 보유_포인트(Member member) {
        return memberRepository.findById(member.getId()).orElseThrow().point();
    }

    private OrderService orderServiceOn(LocalDate date) {
        return orderServiceOn(date, paymentGateway, notificationGateway);
    }

    private OrderService orderServiceWith(PaymentGateway payment, NotificationGateway notification) {
        return orderServiceOn(WEEKDAY, payment, notification);
    }

    /** 커밋 뒤 알림은 트랜잭션이 없는 단위 테스트에서 이벤트를 바로 전달해 확인한다. */
    private OrderService orderServiceOn(LocalDate date, PaymentGateway payment, NotificationGateway notification) {
        ZoneId zone = ZoneId.systemDefault();
        Clock clock = Clock.fixed(date.atStartOfDay(zone).toInstant(), zone);
        OrderCompletedNotification completed = new OrderCompletedNotification(notification);
        return new OrderService(
                new MemberService(memberRepository), new ProductService(productRepository), new CouponService(couponRepository),
                clock, payment, event -> completed.onOrderCompleted((OrderCompleted) event));
    }

    private Member 회원(Grade grade) {
        return memberRepository.save(aMember().grade(grade).build());
    }

    private Product 상품(String name, int price, int stock) {
        return productRepository.save(aProduct().name(name).price(price).stock(stock).build());
    }

    private int 주문한다(OrderService service, Member member, Product product, int quantity, String couponCode) {
        return service.order(member.getId(), List.of(product.getId()), List.of(quantity), couponCode, 0).total().won();
    }

    private int 재고(Product product) {
        return productRepository.findById(product.getId()).getStock();
    }
}
