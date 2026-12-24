package nextstep.product.application;

import lombok.RequiredArgsConstructor;
import nextstep.product.domain.Product;
import nextstep.product.domain.ProductQuantities;
import nextstep.product.domain.ProductQuantity;
import nextstep.product.infra.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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

    /** 상품 ID와 수량을 같은 순서로 묶는다. */
    public ProductQuantities findQuantities(List<Long> productIds, List<Integer> quantities) {
        List<ProductQuantity> productQuantities = new ArrayList<>(productIds.size());
        for (int i = 0; i < productIds.size(); i++) {
            Product product = productRepository.findById(productIds.get(i));
            productQuantities.add(new ProductQuantity(product, quantities.get(i)));
        }
        return new ProductQuantities(productQuantities);
    }

    @Transactional
    public void decreaseStocks(ProductQuantities products) {
        products.decreaseStocks();
    }
}
