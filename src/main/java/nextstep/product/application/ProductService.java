package nextstep.product.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.Money;
import nextstep.product.domain.Product;
import nextstep.product.infra.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    /** 상품 가격. 없는 상품이면 NullPointerException이 난다(레거시 동작). */
    public Money priceOf(Long productId) {
        return productRepository.findById(productId).price();
    }

    /** 재고가 모자란 상품이 하나라도 있으면 주문을 거절한다. */
    public void checkStock(List<ProductQuantity> items) {
        for (ProductQuantity item : items) {
            if (!productRepository.findById(item.productId()).hasStock(item.quantity())) {
                throw new RuntimeException("재고 부족");
            }
        }
    }

    /** 상품마다 재고를 수량만큼 줄인다. */
    @Transactional
    public void decreaseStock(List<ProductQuantity> items) {
        items.forEach(item -> productRepository.findById(item.productId()).decreaseStock(item.quantity()));
    }
}
