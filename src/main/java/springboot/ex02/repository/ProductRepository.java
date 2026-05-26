package springboot.ex02.repository;

import springboot.ex02.model.Product;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(Long id);
}
