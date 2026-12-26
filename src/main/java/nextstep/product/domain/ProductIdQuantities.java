package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 주문 요청의 상품 ID와 수량 묶음 일급 컬렉션. 입력 순서를 유지한다.
 * 상품이 하나 이상이고, 같은 상품 ID가 두 번 나오지 않는다.
 */
public final class ProductIdQuantities {

    private final List<ProductIdQuantity> items;

    /** 같은 순서로 짝을 이루는 상품 ID 목록과 수량 목록에서 만든다. */
    public ProductIdQuantities(List<Long> productIds, List<Integer> quantities) {
        this(pair(productIds, quantities));
    }

    public ProductIdQuantities(List<ProductIdQuantity> items) {
        checkNotEmpty(items);
        checkNoDuplicateProductId(items);
        this.items = List.copyOf(items);
    }

    /** 상품을 잠글 순서. 교착을 막으려고 상품 ID가 작은 것부터 잠근다. */
    public List<Long> lockOrder() {
        return items.stream()
                .map(ProductIdQuantity::productId)
                .sorted()
                .toList();
    }

    /** 읽어 온 상품과 수량을 입력 순서대로 짝짓는다. 없는 상품이 있으면 예외를 던진다. */
    public ProductQuantities toProductQuantities(Products products) {
        return new ProductQuantities(items.stream()
                .map(item -> new ProductQuantity(products.get(item.productId()), item.quantity()))
                .toList());
    }

    private static List<ProductIdQuantity> pair(List<Long> productIds, List<Integer> quantities) {
        checkNotEmpty(productIds);
        checkSameSize(productIds, quantities);
        checkNoNullElement(productIds, quantities);
        List<ProductIdQuantity> items = new ArrayList<>(productIds.size());
        for (int i = 0; i < productIds.size(); i++) {
            items.add(new ProductIdQuantity(productIds.get(i), quantities.get(i)));
        }
        return items;
    }

    private static void checkNotEmpty(List<?> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessRuleException("주문할 상품이 없습니다.");
        }
    }

    private static void checkSameSize(List<Long> productIds, List<Integer> quantities) {
        if (quantities == null || productIds.size() != quantities.size()) {
            throw new BusinessRuleException("상품과 수량의 개수가 같아야 합니다.");
        }
    }

    /** List.of()로 만든 목록은 contains(null)에서 예외가 나므로 stream으로 확인한다. */
    private static void checkNoNullElement(List<Long> productIds, List<Integer> quantities) {
        if (productIds.stream().anyMatch(Objects::isNull) || quantities.stream().anyMatch(Objects::isNull)) {
            throw new BusinessRuleException("상품 ID와 수량은 비어 있을 수 없습니다.");
        }
    }

    private static void checkNoDuplicateProductId(List<ProductIdQuantity> items) {
        Set<Long> productIds = new HashSet<>();
        for (ProductIdQuantity item : items) {
            checkFirstTime(productIds, item.productId());
        }
    }

    private static void checkFirstTime(Set<Long> productIds, Long productId) {
        if (!productIds.add(productId)) {
            throw new BusinessRuleException("같은 상품을 여러 줄로 주문할 수 없습니다.");
        }
    }
}
