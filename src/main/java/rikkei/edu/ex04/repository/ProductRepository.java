package rikkei.edu.ex04.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rikkei.edu.ex04.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
