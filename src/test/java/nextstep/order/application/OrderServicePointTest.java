package nextstep.order.application;

import nextstep.common.domain.BusinessRuleException;
import nextstep.common.domain.Money;
import nextstep.coupon.application.CouponService;
import nextstep.fake.FakeCouponRepository;
import nextstep.fake.FakeMailGateway;
import nextstep.fake.FakeMemberPointRepository;
import nextstep.fake.FakeMemberRepository;
import nextstep.fake.FakePaymentGateway;
import nextstep.fake.FakeProductRepository;
import nextstep.member.application.MemberService;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.point.application.PointService;
import nextstep.point.domain.MemberPoint;
import nextstep.point.domain.Point;
import nextstep.product.application.ProductService;
import nextstep.product.domain.Product;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static nextstep.fixture.MemberBuilder.aMember;
import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** 주문할 때의 포인트 적립과 사용. 평일(수요일)에 주문한다. */
class OrderServicePointTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 12, 16);

    private final FakeMemberRepository memberRepository = new FakeMemberRepository();
    private final FakeProductRepository productRepository = new FakeProductRepository();
    private final FakeMemberPointRepository memberPointRepository = new FakeMemberPointRepository();
    private final FakePaymentGateway paymentGateway = new FakePaymentGateway();
    private final FakeMailGateway mailGateway = new FakeMailGateway();

    private final OrderService orderService = new OrderService(new MemberService(memberRepository), new ProductService(productRepository),
            new CouponService(new FakeCouponRepository()), new PointService(memberPointRepository), paymentGateway, mailGateway,
            Clock.fixed(WEDNESDAY.atStartOfDay(ZONE).toInstant(), ZONE));

    private Member 회원(Grade grade) {
        return memberRepository.save(aMember().grade(grade).build());
    }

    private Product 상품(int price) {
        return productRepository.save(aProduct().price(price).build());
    }

    private void 보유_포인트(Member member, int point) {
        memberPointRepository.save(new MemberPoint(member.getId(), new Point(point)));
    }

    private Point 보유_포인트(Member member) {
        return memberPointRepository.findByMemberId(member.getId()).orElseThrow().getPoint();
    }

    private OrderResult 한개_주문(Member member, Product product) {
        return orderService.order(new OrderCommand(member.getId(), List.of(product.getId()), List.of(1), null));
    }

    private OrderResult 포인트를_사용해_한개_주문(Member member, Product product, int usePoint) {
        return orderService.order(new OrderCommand(member.getId(), List.of(product.getId()), List.of(1), null, usePoint));
    }

    @Nested
    class 포인트_적립 {

        @Test
        void 주문하면_결제_금액과_적립_포인트를_돌려준다() {
            OrderResult result = 한개_주문(회원(Grade.NORMAL), 상품(30_000));

            // 30,000 + 배송비 3,000 = 33,000 → (33,000 - 3,000) × 1% = 300
            assertThat(result).isEqualTo(new OrderResult(new Money(33_000), Point.ZERO, new Point(300)));
        }

        @Test
        void 포인트가_없던_회원은_적립_포인트만큼_보유한다() {
            Member member = 회원(Grade.NORMAL);

            한개_주문(member, 상품(30_000));

            assertThat(보유_포인트(member)).isEqualTo(new Point(300));
        }

        @Test
        void 포인트가_있던_회원은_보유_포인트에_적립_포인트가_더해진다() {
            Member member = 회원(Grade.GOLD);
            보유_포인트(member, 1_000);

            한개_주문(member, 상품(60_000));

            // 60,000 × 0.95 = 57,000 → 57,000 × 2% = 1,140
            assertThat(보유_포인트(member)).isEqualTo(new Point(2_140));
        }

        @Test
        void 주문이_실패하면_적립하지_않는다() {
            Member member = 회원(Grade.NORMAL);
            Product product = productRepository.save(aProduct().stock(1).build());

            assertThatThrownBy(() -> orderService.order(
                    new OrderCommand(member.getId(), List.of(product.getId()), List.of(2), null)))
                    .hasMessage("재고 부족");

            assertThat(memberPointRepository.findByMemberId(member.getId())).isEmpty();
        }

        @Test
        void 결제는_결제_금액으로_하고_메일에도_결제_금액을_적는다() {
            Member member = 회원(Grade.NORMAL);

            한개_주문(member, 상품(30_000));

            assertThat(paymentGateway.payments()).extracting(FakePaymentGateway.Payment::amount).containsExactly(33_000);
            assertThat(mailGateway.mails()).extracting(FakeMailGateway.Mail::content).containsExactly("주문 완료: 33000");
        }
    }

    @Nested
    class 포인트_사용 {

        @Test
        void 포인트를_사용하면_결제_금액과_사용한_포인트와_적립_포인트를_돌려준다() {
            Member member = 회원(Grade.GOLD);
            보유_포인트(member, 10_000);

            OrderResult result = 포인트를_사용해_한개_주문(member, 상품(60_000), 5_000);

            // 60,000 × 0.95 = 57,000 - 5,000 = 52,000 → 52,000 × 2% = 1,040
            assertThat(result).isEqualTo(new OrderResult(new Money(52_000), new Point(5_000), new Point(1_040)));
        }

        @Test
        void 보유_포인트에서_사용한_포인트를_빼고_적립_포인트를_더한다() {
            Member member = 회원(Grade.GOLD);
            보유_포인트(member, 10_000);

            포인트를_사용해_한개_주문(member, 상품(60_000), 5_000);

            // 10,000 - 5,000 + 1,040
            assertThat(보유_포인트(member)).isEqualTo(new Point(6_040));
        }

        @Test
        void 보유_포인트를_모두_사용할_수_있다() {
            Member member = 회원(Grade.VIP);
            보유_포인트(member, 3_000);

            포인트를_사용해_한개_주문(member, 상품(20_000), 3_000);

            // 20,000 × 0.9 = 18,000 - 3,000 = 15,000 → 15,000 × 3% = 450 → 3,000 - 3,000 + 450
            assertThat(보유_포인트(member)).isEqualTo(new Point(450));
        }

        @Test
        void 포인트를_뺀_금액을_결제한다() {
            Member member = 회원(Grade.GOLD);
            보유_포인트(member, 10_000);

            포인트를_사용해_한개_주문(member, 상품(60_000), 5_000);

            assertThat(paymentGateway.payments()).extracting(FakePaymentGateway.Payment::amount).containsExactly(52_000);
        }
    }

    @Nested
    class 포인트_사용_실패 {

        @ParameterizedTest(name = "보유 {0}P, 상품 {1}원, 사용 {2}P → {3}")
        @CsvSource(delimiter = '|', value = {
                "2000  | 30000 | 3000  | 보유 포인트보다 많이 사용할 수 없습니다.",
                "2000  | 30000 | 150   | 포인트는 100포인트 단위로 사용할 수 있습니다.",
                "2000  | 30000 | -100  | 포인트는 0포인트 이상 사용할 수 있습니다.",
                "50000 | 10000 | 20000 | 결제 금액보다 많은 포인트를 사용할 수 없습니다.",
        })
        void 사용_조건을_어기면_실패하고_결제_재고_포인트_메일이_바뀌지_않는다(int 보유, int 가격, int 사용, String 사유) {
            Member member = 회원(Grade.NORMAL);
            보유_포인트(member, 보유);
            Product product = productRepository.save(aProduct().price(가격).stock(10).build());

            assertThatThrownBy(() -> 포인트를_사용해_한개_주문(member, product, 사용))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage(사유);

            assertThat(paymentGateway.payments()).isEmpty();
            assertThat(product.getStock()).isEqualTo(10);
            assertThat(보유_포인트(member)).isEqualTo(new Point(보유));
            assertThat(mailGateway.mails()).isEmpty();
        }
    }
}
