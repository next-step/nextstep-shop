package nextstep.product.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.product.domain.Product;
import nextstep.product.domain.ProductQuantities;
import nextstep.product.domain.ProductQuantity;
import nextstep.product.infra.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public Long register(String name, int price, int stock) {
        return productRepository.save(new Product(name, price, stock)).getId();
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    /**
     * 상품 ID와 수량을 같은 순서로 묶는다. 상품은 쓰기 락으로 잠가서 읽는다.
     * 교착을 막으려고 상품 ID가 작은 것부터 잠근다. 이 락은 주문 트랜잭션이 끝날 때까지 유지된다.
     */
    @Transactional
    public ProductQuantities findQuantities(List<Long> productIds, List<Integer> quantities) {
        checkInput(productIds, quantities);
        Map<Long, Product> products = lockInIdOrder(productIds);
        List<ProductQuantity> productQuantities = new ArrayList<>(productIds.size());
        for (int i = 0; i < productIds.size(); i++) {
            productQuantities.add(new ProductQuantity(products.get(productIds.get(i)), quantities.get(i)));
        }
        return new ProductQuantities(productQuantities);
    }

    private void checkInput(List<Long> productIds, List<Integer> quantities) {
        checkNotEmpty(productIds);
        checkSameSize(productIds, quantities);
        checkNoNullElement(productIds, quantities);
    }

    private void checkNotEmpty(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            throw new BusinessRuleException("주문할 상품이 없습니다.");
        }
    }

    private void checkSameSize(List<Long> productIds, List<Integer> quantities) {
        if (quantities == null || productIds.size() != quantities.size()) {
            throw new BusinessRuleException("상품과 수량의 개수가 같아야 합니다.");
        }
    }

    /** List.of()로 만든 목록은 contains(null)에서 예외가 나므로 stream으로 확인한다. */
    private void checkNoNullElement(List<Long> productIds, List<Integer> quantities) {
        if (productIds.stream().anyMatch(Objects::isNull) || quantities.stream().anyMatch(Objects::isNull)) {
            throw new BusinessRuleException("상품 ID와 수량은 비어 있을 수 없습니다.");
        }
    }

    private Map<Long, Product> lockInIdOrder(List<Long> productIds) {
        Map<Long, Product> products = new HashMap<>();
        for (Long productId : new TreeSet<>(productIds)) {
            products.put(productId, lock(productId));
        }
        return products;
    }

    private Product lock(Long productId) {
        Product product = productRepository.findWithLockById(productId);
        if (product == null) {
            throw new BusinessRuleException("존재하지 않는 상품입니다: " + productId);
        }
        return product;
    }

    @Transactional
    public void decreaseStocks(ProductQuantities products) {
        products.decreaseStocks();
    }
}
