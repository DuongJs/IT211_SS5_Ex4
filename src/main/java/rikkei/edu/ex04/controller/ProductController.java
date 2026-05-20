package rikkei.edu.ex04.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rikkei.edu.ex04.model.Product;
import rikkei.edu.ex04.repository.ProductRepository;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public ResponseEntity<List<Product>> findAll() {
        List<Product> products = productRepository.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> findOne(@PathVariable("id") Long id) {
        Optional<Product> result = productRepository.findById(id);

        if (result.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result.get());
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody Product input) {
        input.setId(null);
        Product created = productRepository.save(input);

        URI location = URI.create("/products/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> replace(
            @PathVariable("id") Long id,
            @Valid @RequestBody Product input
    ) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        input.setId(id);
        Product saved = productRepository.save(input);
        return ResponseEntity.ok(saved);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Product> patch(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> changes
    ) {
        Optional<Product> opt = productRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Product current = opt.get();

        Object nameValue = changes.get("name");
        if (nameValue != null) {
            String newName = nameValue.toString().trim();
            if (newName.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            current.setName(newName);
        }

        Object priceValue = changes.get("price");
        if (priceValue != null) {
            double newPrice;
            try {
                newPrice = Double.parseDouble(priceValue.toString());
            } catch (NumberFormatException ex) {
                return ResponseEntity.badRequest().build();
            }
            if (newPrice <= 0) {
                return ResponseEntity.badRequest().build();
            }
            current.setPrice(newPrice);
        }

        Product saved = productRepository.save(current);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable("id") Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
