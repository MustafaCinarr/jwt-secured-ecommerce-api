package com.mustafacinar.ecommerce.api.product;

import com.mustafacinar.ecommerce.api.product.dto.CreateProductRequest;
import com.mustafacinar.ecommerce.api.product.dto.UpdateProductRequest;
import com.mustafacinar.ecommerce.application.product.ProductService;
import com.mustafacinar.ecommerce.domain.product.Product;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public Product create(@RequestBody @Valid CreateProductRequest request) {
        return productService.create(
                request.name(),
                request.description(),
                request.price(),
                request.stock()
        );
    }

    @GetMapping("{id}")
    public Product get(@PathVariable Long id) {
        return productService.get(id);
    }

    @GetMapping
    public List<Product> list() {
        return productService.list();
    }

    @PutMapping("{id}")
    public Product update(@PathVariable Long id, @RequestBody @Valid UpdateProductRequest request) {
        return productService.update(
                id,
                request.name(),
                request.description(),
                request.price(),
                request.stock(),
                request.active()
        );
    }

    @DeleteMapping("{id}")
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }
}
