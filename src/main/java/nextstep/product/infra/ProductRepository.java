package nextstep.product.infra;

import nextstep.product.domain.Product;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.Repository;

import javax.persistence.LockModeType;

import java.util.List;

public interface ProductRepository extends Repository<Product, Long> {

    Product findById(Long id);

    /** 상품 행을 비관적 쓰기 락으로 잠가서 읽는다. 트랜잭션 안에서만 쓴다. 없으면 null. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Product findWithLockById(Long id);

    List<Product> findAll();

    Product save(Product product);
}
