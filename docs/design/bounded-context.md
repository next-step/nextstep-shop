# Bounded Context 나누기

4단계 리뷰 피드백: "Repository에 직접 접근하지 말고 Service 객체를 추가해 관련 로직을 이동해 보면 어떨까? 이번 기회에 DDD의 전략적 설계도 적용해 Bounded Context도 나눠보는 경험을 해보면 어떨까?"

## 지금 상태

패키지는 이미 `member`, `product`, `coupon`, `order`, `point`로 나뉘어 있다. 하지만 경계는 없다.

- `OrderService`가 다른 패키지의 Repository 4개(`MemberRepository`, `ProductRepository`, `CouponRepository`, `MemberPointRepository`)를 직접 쓴다.
- 주문이 다른 패키지의 엔티티를 직접 바꾼다. `OrderLine`이 `Product`를 들고 `product.decreaseStock()`을 부르고, `OrderService`가 `MemberPoint.use()`·`earn()`을 부른다.
- 패키지가 서로의 클래스를 import한다. 아래에서 "A가 B의 X를 쓴다"는 A 패키지 코드가 B 패키지의 클래스 X를 import해서 쓴다는 뜻이다. 필드로 들고 있다는 뜻이 아니다.

| 쓰는 쪽 | 쓰는 클래스 | 어디서 | 문제 |
| --- | --- | --- | --- |
| `order` | `coupon`의 `CouponPolicy`, `NoDiscount`, `CouponRepository` | `Order`가 `CouponPolicy`를 필드로 받고, `OrderService`가 쿠폰을 조회한다 | `coupon`과 순환 |
| `coupon` | `order`의 `OrderAmount` | `CouponPolicy.applyTo(OrderAmount, Grade)`, `FreeShipping`이 `amount.freeShipping()`을 부른다 | `order`와 순환 |
| `order` | `product`의 `Product`, `ProductRepository` | `OrderLine`이 `Product`를 필드로 들고 재고를 바꾼다 | `product`와 순환 |
| `product` | `order`의 `Quantity` | `Product.hasStock(Quantity)`, `decreaseStock(Quantity)`, `priceOf(Quantity)` | `order`와 순환 |
| `order` | `member`의 `Member`, `Grade`, `MemberRepository` | `OrderService`가 회원을 조회해 등급·카드 번호·이메일을 꺼낸다 | 엔티티를 직접 쓴다 |
| `order` | `point`의 `MemberPoint`, `Point`, `PointUsage`, `MemberPointRepository` | `OrderService`가 `MemberPoint.use()`·`earn()`을 부르고 저장한다 | 엔티티를 직접 바꾼다 |
| `member` | `point`의 `Point` | `Grade.earn(Money)`이 `Point`를 돌려준다 | 회원 등급이 포인트 타입에 묶인다 |
| `coupon` | `member`의 `Grade` | `FreeShipping`이 `grade.isShippingFree()`를 묻는다 | 문제없음 |

## 컨텍스트

| 컨텍스트 | 책임 | 가진 것 |
| --- | --- | --- |
| 주문 (핵심) | 결제 금액 계산 순서, 결제, 주문 완료 메일 | `Order`, `OrderAmount`, `OrderLines`, `Shipping`, `PaymentGateway`, `MailGateway` |
| 회원 | 가입, 등급 | `Member`, `Grade` |
| 상품 | 상품 가격, 재고 | `Product` |
| 쿠폰 | 쿠폰 등록, 쿠폰 종류별 할인 정책 | `Coupon`, `CouponKind`, 각 할인 정책 |
| 포인트 | 보유 포인트, 사용·적립 규칙 | `MemberPoint`, `Point`, `PointUsage` |
| 공유 커널 | 모든 컨텍스트가 같은 뜻으로 쓰는 값 | `Money`, `Quantity`, `BusinessRuleException` |

### 중요도 분류

| 분류 | 뜻 | 컨텍스트 |
| --- | --- | --- |
| 핵심 도메인 (Core Domain) | 사업의 차별점이라 가장 공들이는 곳 | 주문 (할인·배송비·포인트 사용과 적립 대상 금액 계산 순서) |
| 지원 하위 도메인 (Supporting Subdomain) | 핵심을 돕지만 이 사업에 맞게 만들어야 하는 곳 | 쿠폰, 포인트 |
| 일반 하위 도메인 (Generic Subdomain) | 어디서나 비슷해 사다 써도 되는 곳 | 회원, 상품(재고) |

### 주문의 하위 구조가 아니다

컨텍스트들은 나란히 있는 동료이고, 주문은 그중 핵심일 뿐이다. 의존 방향은 "누가 누구를 부르는지"이지 "누가 누구를 포함하는지"가 아니다. "하위 도메인"도 주문의 하위가 아니라 사업 전체(쇼핑몰)를 나눈 조각이라는 뜻이다.

- 상품·포인트·회원은 주문 패키지의 클래스를 쓰지 않는다. 주문이 없어도 상품 등록·조회, 포인트 조회, 회원 가입·등급 변경은 그대로 동작한다.
- 쿠폰은 할인 정책만 주문이 정한 모양(`CouponPolicy`)을 따른다. 쿠폰 엔티티, 등록·조회 API, 쿠폰 종류(`CouponKind`)는 쿠폰 컨텍스트가 갖는다.
- 하위 구조라면 주문이 다른 컨텍스트의 데이터와 생명주기를 소유해야 한다. TO-BE는 반대로, 주문이 하던 재고 차감과 포인트 저장을 상품·포인트 컨텍스트에 돌려준다.

## 컨텍스트 맵

TO-BE에서 각 컨텍스트가 다른 컨텍스트의 어떤 클래스를 쓰는지다. 표에 없는 클래스는 쓰지 않는다.

| 쓰는 쪽 | 쓰는 클래스 | 이유 |
| --- | --- | --- |
| 주문 | 회원의 `MemberService`, `Orderer`, `Grade` | 주문자 정보(`Orderer`: 등급, 카드 번호, 이메일)를 받고, 등급 할인·배송비 면제를 `Grade`에 묻는다 |
| 주문 | 상품의 `ProductService`, `ProductQuantity` | 가격을 받고, 재고 확인·차감을 맡긴다. `ProductQuantity`(상품 ID와 수량)로 요청한다 |
| 주문 | 포인트의 `PointService`, `Point`, `PointUsage` | 포인트 사용·적립을 맡긴다 |
| 쿠폰 | 주문의 `CouponPolicy`, `OrderAmount`, `CouponPolicies` | 주문이 정한 할인 정책 인터페이스를 구현한다 |
| 쿠폰 | 회원의 `Grade` | 무료 배송 쿠폰이 배송비 면제 등급인지 묻는다 |
| 포인트 | 회원의 `Grade` | 등급별 적립률을 정한다 |
| 모두 | 공유 커널의 `Money`, `Quantity`, `BusinessRuleException` | 같은 뜻으로 쓰는 값 |

- 주문은 쿠폰 패키지의 클래스를 하나도 쓰지 않는다. 주문이 인터페이스(`CouponPolicy`, `CouponPolicies`)를 정하고 쿠폰이 구현한다(의존성 역전). 그래서 순환이 없다.
- 상품과 회원은 다른 컨텍스트의 클래스를 쓰지 않는다(공유 커널 제외).
- 모든 컨텍스트는 같은 프로세스, 같은 DB, 같은 트랜잭션에서 돈다. 컨텍스트 사이 호출은 Application Service나 주문이 정한 인터페이스를 통한다. 이벤트나 별도 DB는 범위 밖이다.

관계 유형(DDD 컨텍스트 맵 패턴):

| 관계 | 패턴 | 뜻 |
| --- | --- | --- |
| 모두 | 공유 커널 (Shared Kernel) | `Money`, `Quantity`, `BusinessRuleException`을 함께 소유한다 |
| 주문 → 상품, 포인트 | 고객/공급자 (Customer/Supplier) | 주문(고객)이 필요한 것을 요구하고, 상품·포인트(공급자)가 Service로 제공한다 |
| 주문 → 회원 | 공개 호스트 서비스 (Open Host Service) | 회원이 주문자 정보 `Orderer`를 공개 값으로 제공한다 |
| 쿠폰 → 주문 | 순응자 (Conformist) | 쿠폰이 주문의 모델을 그대로 따른다. 아래 "쿠폰과 주문의 관계" 참고 |

## 컨텍스트 사이에 주고받는 것

다른 컨텍스트의 엔티티는 넘기지 않는다. ID를 건네고, 필요한 값만 받는다.

| 주문이 부르는 곳 | 건네는 것 | 받는 것 / 하는 일 |
| --- | --- | --- |
| 회원 `MemberService` | 회원 ID | 주문자 정보: 등급, 카드 번호, 이메일 |
| 상품 `ProductService` | 상품 ID / `ProductQuantity` 목록 | `priceOf(상품 ID)`로 주문 항목의 가격. 재고 확인(`checkStock`)과 재고 차감(`decreaseStock`)은 상품 컨텍스트가 한다 |
| 쿠폰 (`CouponPolicies` 구현) | 쿠폰 코드 | 할인 정책(`CouponPolicy`) |
| 포인트 `PointService` | 등급과 적립 대상 금액 / 회원 ID와 사용·적립 포인트 | `earnablePoint`로 적립 포인트를 정하고, `use`(보유 포인트 검사·차감)와 `earn`(적립)은 포인트 컨텍스트가 한다 |

## 순환을 끊는 방법

- **`Quantity`를 공유 커널로 옮긴다.** 주문과 상품이 같은 뜻(주문 수량 = 재고에서 빠질 수량)으로 쓴다.
- **`CouponPolicy`를 주문 도메인(`order.domain`)으로 옮긴다.** 할인 정책은 "`OrderAmount`를 받아 새 `OrderAmount`를 돌려준다"는 주문 금액 계산 규칙이다.
- **쿠폰 조회 인터페이스 `CouponPolicies`(`policyOf(쿠폰 코드)`)를 주문 애플리케이션 층(`order.application`)에 둔다.** 저장소에서 찾는 일이라 도메인이 아니라 애플리케이션 층의 포트다. 쿠폰 컨텍스트가 구현한다. 주문이 `CouponService`를 직접 부르면 `order`가 `coupon`의 클래스를 쓰게 되어 순환이 다시 생기기 때문이다. 코드가 없을 때 주는 `NoDiscount`도 구현 쪽으로 옮긴다.
- 자세한 근거는 아래 "쿠폰과 주문의 관계"에 적었다.
- **등급별 적립률을 포인트 컨텍스트로 옮긴다.** 적립률은 포인트 규칙이다. 포인트 컨텍스트가 회원의 `Grade`를 보고 적립률을 정하면, `member`는 `Point`를 import하지 않아도 된다.
  - 등급 할인율과 배송비 면제는 지금처럼 `Grade`에 둔다. 주문과 쿠폰이 `Grade`에 묻는다.

## 쿠폰과 주문의 관계

### 의존성 역전: 주문이 정하는 것은 정책의 "모양"이다

인터페이스를 쓰는 쪽(주문)이 인터페이스를 갖고, 쿠폰이 구현한다(의존성 역전, 분리된 인터페이스).

- `CouponPolicy`는 허용하는 쿠폰 종류의 목록이 아니다. "`OrderAmount`를 받아 새 `OrderAmount`를 돌려주는 것이면 무엇이든 받는다"는 약속이다.
- 정액·정률·무료 배송 같은 종류는 쿠폰 컨텍스트가 `CouponKind`로 정한다. 주문은 종류를 모른다. 새 쿠폰 종류가 생겨도 주문은 바뀌지 않는다.
- 핵심 도메인(주문)이 주변 컨텍스트(쿠폰)에 의존하지 않고, 자주 바뀌는 쪽(쿠폰 종류)이 잘 바뀌지 않는 쪽(주문 금액 모델)을 따른다.

### 관계 유형: 쿠폰이 순응자(Conformist)다

쿠폰은 주문의 모델(`OrderAmount`, `CouponPolicy`)을 번역 없이 그대로 쓴다. 주문이 모델을 정하는 상류, 쿠폰이 따르는 하류다.

- 대가: 쿠폰이 `OrderAmount`에 묶인다. 쿠폰이 부르는 `discount()`, `percentOff()`, `freeShipping()`, `isProductTotalLessThan()`은 주문이 바깥에 공개한 연산이므로 바꿀 때 쿠폰 쪽 영향을 함께 본다.

### 고른 방법과 버린 방법

| | A. 쿠폰이 주문의 인터페이스를 구현 (선택) | B. 주문 쪽 부패 방지 계층(ACL)이 쿠폰을 번역 |
| --- | --- | --- |
| 구조 | `order.domain.CouponPolicy`를 쿠폰이 구현한다 | 주문이 포트를 정하고, 주문 쪽 어댑터가 `CouponService`를 불러 쿠폰의 혜택 정보(정액 6,000원, 10%·한도 5,000원 등)를 주문의 할인 정책으로 바꾼다 |
| 의존 | 쿠폰 → 주문 | 주문(어댑터) → 쿠폰. 쿠폰은 주문의 클래스를 쓰지 않는다 |
| 관계 | 쿠폰이 순응자 | 주문이 ACL로 자기 모델을 지킨다 |
| 새 쿠폰 종류 | 쿠폰 쪽에 정책 하나와 `CouponKind` 상수 하나 | 쿠폰의 혜택 정보와 주문 쪽 번역 코드를 둘 다 고친다 |

A를 고른 이유:

- 할인은 주문 금액 계산 순서(등급 → 쿠폰 → 배송비 → 일요일 → 포인트)의 한 단계이고, 쿠폰은 그 단계에 끼우는 부품이다.
- 3단계에서 만든 "새 쿠폰은 정책 하나 추가로 끝난다(`OrderService`는 바뀌지 않는다)"는 구조를 지킨다.
- 쿠폰이 주문과 별개로 혜택을 정의해야 하는 요구(예: 다른 서비스에서도 쓰는 쿠폰)가 생기면 B로 바꾼다.

## AS-IS / TO-BE

### 패키지 의존

| 쓰는 쪽 | AS-IS에서 쓰는 다른 패키지 클래스 | TO-BE에서 쓰는 다른 패키지 클래스 |
| --- | --- | --- |
| `order` | `Member`, `Grade`, `MemberRepository` / `Product`, `ProductRepository` / `CouponPolicy`, `NoDiscount`, `CouponRepository` / `MemberPoint`, `Point`, `PointUsage`, `MemberPointRepository` | `MemberService`, `Orderer`, `Grade` / `ProductService`, `ProductQuantity` / `PointService`, `Point`, `PointUsage` |
| `coupon` | `OrderAmount`, `Grade` | `CouponPolicy`, `CouponPolicies`, `OrderAmount`, `Grade` |
| `product` | `order`의 `Quantity` | 없음(`common`의 `Quantity`) |
| `point` | 없음 | `Grade` |
| `member` | `Point` | 없음 |
| 순환 | `order` ↔ `coupon`, `order` ↔ `product` | 없음 |

### 컨텍스트별

| 컨텍스트 | AS-IS | TO-BE |
| --- | --- | --- |
| 주문 | `OrderService`가 Repository 4개로 회원·상품·쿠폰·포인트를 직접 조회하고 바꾼다 | 각 컨텍스트의 Service만 부른다. 결제 금액 계산과 흐름 조율만 한다 |
| 주문 | `OrderLine(Product, Quantity)`: 상품 엔티티를 들고 가격 계산·재고 확인·재고 차감을 한다 | `OrderLine(가격, Quantity)`: 금액 계산만 한다. 금액 계산에 상품 ID는 필요 없어 들지 않는다 |
| 주문 | `Order.earnedPoint(date)`가 `Grade.earn()`으로 적립 포인트까지 계산한다 | `Order`는 적립 대상 금액까지만 계산한다. 적립 포인트는 포인트 컨텍스트가 정한다 |
| 주문 | 주문자로 `Member` 엔티티를 받아 `getGrade()`·`getCardNo()`·`getEmail()`을 꺼낸다 | 회원 컨텍스트가 정의한 주문자 정보 값(`Orderer`: 등급, 카드 번호, 이메일)을 받는다 |
| 상품 | `ProductService`는 등록·목록 조회만 한다. 재고는 주문이 바꾼다 | `ProductService`가 가격 조회, 재고 확인, 재고 차감을 한다 |
| 상품 | `Product`가 `order.domain.Quantity`를 받는다 | `common`의 `Quantity`를 받는다 |
| 쿠폰 | `CouponPolicy`가 `coupon` 패키지에 있고 `OrderAmount`를 주고받는다(순환) | `CouponPolicy`는 주문 컨텍스트에 있고, 쿠폰이 구현한다 |
| 쿠폰 | 주문이 `CouponRepository.findByCode()`로 쿠폰을 찾는다 | 쿠폰 컨텍스트가 주문의 `CouponPolicies`를 구현해 쿠폰 코드로 할인 정책을 준다. 코드가 없으면 할인 없음, 등록되지 않은 코드면 null(레거시 NPE 유지) |
| 포인트 | `PointService`는 조회만 한다. 사용·적립은 주문이 `MemberPoint`를 직접 바꾸고 저장한다 | `PointService`가 사용(보유 포인트 검사·차감)과 적립을 한다 |
| 포인트 | 등급별 적립률이 `Grade`에 있어 `Grade`가 `Point`를 돌려준다 | 포인트 컨텍스트가 `Grade`를 보고 적립률을 정한다. `Grade`는 `Point`를 쓰지 않는다 |
| 회원 | `MemberService.find()`가 `Member` 엔티티를 돌려준다 | 회원 컨텍스트에 `Orderer`를 정의하고, `MemberService`가 회원 ID로 `Orderer`를 돌려주는 메서드를 더한다 |

### `OrderService.order()`

AS-IS

```java
Member member = memberRepository.findById(command.memberId()).orElseThrow();
OrderLines orderLines = orderLines(command.productIds(), command.quantities()); // productRepository.findById
orderLines.checkStock();
PointUsage pointUsage = new PointUsage(command.usePoint());
Order order = new Order(member.getGrade(), orderLines, coupon(command.couponCode()), pointUsage); // couponRepository
LocalDate today = LocalDate.now(clock);
Money total = order.payment(today);
Point earnedPoint = order.earnedPoint(today);
MemberPoint memberPoint = memberPointOf(member);                              // memberPointRepository
memberPoint.use(pointUsage);

paymentGateway.pay(member.getCardNo(), total.toInt());
orderLines.decreaseStock();
memberPoint.earn(earnedPoint);
memberPointRepository.save(memberPoint);
mailGateway.send(member.getEmail(), "주문 완료: " + total.toInt());
```

TO-BE (구현한 코드)

```java
Orderer orderer = memberService.orderer(command.memberId());
List<ProductQuantity> items = command.productQuantities();
OrderLines orderLines = orderLines(items);            // productService.priceOf(상품 ID)로 가격만 받는다
productService.checkStock(items);
PointUsage pointUsage = new PointUsage(command.usePoint());
Order order = new Order(orderer.grade(), orderLines, couponPolicies.policyOf(command.couponCode()), pointUsage);
LocalDate today = LocalDate.now(clock);
Money total = order.payment(today);
Point earnedPoint = pointService.earnablePoint(orderer.grade(), order.pointEarnableAmount(today));
pointService.use(command.memberId(), pointUsage);    // 보유 포인트 검사·차감

paymentGateway.pay(orderer.cardNo(), total.toInt());
productService.decreaseStock(items);
pointService.earn(command.memberId(), earnedPoint);
mailGateway.send(orderer.email(), "주문 완료: " + total.toInt());
```

처리 순서와 실패 지점은 AS-IS와 같다. 다른 컨텍스트의 Repository와 엔티티가 `OrderService`에서 사라진다.

## 조율 코드의 위치

`OrderService`는 DDD의 애플리케이션 서비스(클린 아키텍처의 유스케이스)다. 여러 컨텍스트를 조율하는 이 코드를 어디에 둘지 세 가지를 비교했다.

| | 지금 구조 (선택) | 대안 1. 컨텍스트 위의 유스케이스 | 대안 2. 주문의 포트 (헥사고날) |
| --- | --- | --- | --- |
| 구조 | 주문 컨텍스트의 `OrderService`가 `MemberService`·`ProductService`·`PointService`와 `CouponPolicies`를 부른다 | 컨텍스트 밖의 유스케이스(예: `PlaceOrder`)가 각 컨텍스트의 Service와 주문의 금액 계산을 조율한다 | 주문이 회원·상품·포인트에 필요한 인터페이스를 정하고(쿠폰의 `CouponPolicies`처럼), 각 컨텍스트가 구현한다 |
| 주문의 의존 | 회원·상품·포인트의 애플리케이션 층 | 회원의 `Grade`만(금액 계산) | 회원의 `Grade`만 |
| 장점 | 층이 적고 흐름이 한눈에 보인다 | 컨텍스트끼리 서로 부르지 않는다. 여러 컨텍스트를 묶는 흐름과 트랜잭션 경계가 한 곳에 드러난다 | 주문이 다른 컨텍스트의 Service를 모른다 |
| 단점 | 주문이 다른 컨텍스트의 Service에 묶인다 | 층이 하나 늘고, 주문 쪽 Service가 위임만 하는 얇은 코드가 되기 쉽다 | 컨텍스트마다 인터페이스와 구현이 늘어난다 |

지금 구조를 고른 이유:

- 리뷰 요청("Repository 대신 Service에 위임", "Bounded Context 나누기")을 지금 구조로 충족한다.
- 여러 컨텍스트를 조율하는 흐름이 주문 하나뿐이라 층을 더 두면 얻는 것보다 복잡도가 크다.

대안 1로 바꾸는 시점: 주문 말고도 여러 컨텍스트를 묶는 흐름이 생길 때(예: 주문 취소 시 포인트 복원과 재고 복구). 이름은 "-er 지양" 규칙에 따라 `OrderOrchestrator`·`OrderFacade`보다 하는 일을 드러내는 `PlaceOrder`(주문하기) 같은 이름을 쓴다.

## 지킬 것

- 동작을 바꾸지 않는다. 특성 테스트(`OrderServiceTest`)와 인수 테스트는 그대로 통과해야 한다.
  - 레거시 동작도 그대로 둔다. 예: 없는 상품 ID(`ProductRepository.findById`가 null) → NPE, 등록되지 않은 쿠폰 코드 → NPE, 재고 부족 → `RuntimeException("재고 부족")`.
  - 처리 순서도 그대로 둔다: 회원 조회 → 주문 항목 → 재고 확인 → 포인트 사용 검증 → 주문 생성 → 금액 계산 → 보유 포인트 차감 → 결제 → 재고 차감 → 포인트 적립 → 메일.
- 각 이동은 확장 → 이전 → 축소로 하고, 새 Service 메서드는 TDD로 만든다.

## 진행 순서

상태: 1~6 모두 완료했다. 각 패키지가 import하는 다른 컨텍스트의 클래스가 "패키지 의존" 표의 TO-BE 열과 같고, 순환이 없다.

1. 공유 커널 정리: `Quantity`를 `common`으로 옮긴다.
2. 상품: `ProductService`가 가격 조회·재고 확인·재고 차감을 맡는다. `OrderLine`은 `Product` 대신 가격·수량을 든다. `OrderService`에서 `ProductRepository`를 뺀다.
3. 포인트: `PointService`가 포인트 사용·적립을 맡는다. 등급별 적립률을 포인트 컨텍스트로 옮긴다. `OrderService`에서 `MemberPointRepository`를 뺀다.
4. 쿠폰: `CouponPolicy`를 주문 컨텍스트로 옮기고, 주문 컨텍스트의 `CouponPolicies`를 쿠폰 컨텍스트가 구현해 쿠폰 코드로 할인 정책을 준다. `OrderService`에서 `CouponRepository`를 뺀다.
5. 회원: 회원 컨텍스트에 `Orderer`를 정의하고 `MemberService`가 돌려준다. `OrderService`에서 `MemberRepository`를 뺀다.
6. 패키지 의존 확인: 각 패키지가 "패키지 의존" 표의 TO-BE 열에 있는 클래스만 import하는지 확인한다. ArchUnit 테스트 `BoundedContextTest`가 이 규칙(순환 없음, 다른 컨텍스트의 Repository 금지, 컨텍스트별로 쓸 수 있는 클래스)을 검사한다. 표를 바꾸면 테스트도 함께 바꾼다.

## 정한 것

- 범위: 리뷰어는 "일부 객체라도"라고 했지만 상품·포인트·쿠폰·회원을 모두 분리했다. `OrderService`는 다른 컨텍스트의 Repository를 하나도 쓰지 않는다.
- 주문자 정보(등급, 카드 번호, 이메일)는 회원 컨텍스트가 `Orderer`로 정의하고 `MemberService`가 돌려준다.
  - 주문 컨텍스트가 정의하면 `MemberService`가 주문 패키지의 클래스를 돌려주게 되어 `member` → `order` 순환이 생긴다. 이를 피하려면 쿠폰처럼 주문이 인터페이스를 정하고 회원이 구현해야 하는데, 회원 쪽에 두는 편이 단순하다.
