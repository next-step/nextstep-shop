package nextstep.product.application;

import lombok.RequiredArgsConstructor;
import nextstep.product.domain.Product;
import nextstep.product.domain.ProductIdQuantities;
import nextstep.product.domain.ProductName;
import nextstep.product.domain.ProductPrice;
import nextstep.product.domain.ProductQuantities;
import nextstep.product.domain.Products;
import nextstep.product.domain.Stock;
import nextstep.product.infra.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public Long register(String name, int price, int stock) {
        Product product = new Product(new ProductName(name), new ProductPrice(price), new Stock(stock));
        return productRepository.save(product).getId();
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    /**
     * 상품을 쓰기 락으로 잠가서 읽고, 요청한 수량과 입력 순서대로 짝짓는다.
     * 잠그는 순서는 ProductIdQuantities.lockOrder()를 따른다. 락은 주문 트랜잭션이 끝날 때까지 유지된다.
     */
    @Transactional
    public ProductQuantities findQuantities(ProductIdQuantities request) {
        List<Product> locked = request.lockOrder().stream()
                .map(productRepository::findWithLockById)
                .filter(Objects::nonNull)
                .toList();
        return request.toProductQuantities(new Products(locked));
    }

    @Transactional
    public void decreaseStocks(ProductQuantities products) {
        products.decreaseStocks();
    }
}
