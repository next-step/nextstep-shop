package nextstep.product.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nextstep.product.domain.Product;

@Getter
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private String name;
    private int price;
    private int stock;

    public ProductResponse(Product product) {
        this(product.getId(), product.getName(), product.getPrice(), product.getStock());
    }
}
