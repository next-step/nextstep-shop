package nextstep.product.domain;

import nextstep.common.domain.BusinessRuleException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 읽어 온 상품 묶음 일급 컬렉션. 상품 ID로 찾는다. */
public final class Products {

    private final Map<Long, Product> products;

    public Products(List<Product> products) {
        this.products = products.stream()
                .collect(Collectors.toUnmodifiableMap(Product::getId, Function.identity()));
    }

    /** 상품 ID의 상품. 없으면 예외를 던진다. */
    public Product get(Long productId) {
        Product product = products.get(productId);
        if (product == null) {
            throw new BusinessRuleException("존재하지 않는 상품입니다: " + productId);
        }
        return product;
    }
}
