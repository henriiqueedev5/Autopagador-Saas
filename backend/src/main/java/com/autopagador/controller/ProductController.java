package com.autopagador.controller;

import com.autopagador.dto.ProductRequest;
import com.autopagador.dto.ProductResponse;
import com.autopagador.entity.Product;
import com.autopagador.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ProductController {
  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @GetMapping("/products/public")
  public List<ProductResponse> listPublic() {
    return productService.listActive().stream()
      .map(this::toResponse)
      .collect(Collectors.toList());
  }

  @GetMapping("/admin/products")
  public List<ProductResponse> listAdmin() {
    return productService.listAll().stream()
      .map(this::toResponse)
      .collect(Collectors.toList());
  }

  @PostMapping("/admin/products")
  public ProductResponse create(@Valid @RequestBody ProductRequest request) {
    return toResponse(productService.create(request));
  }

  @PutMapping("/admin/products/{id}")
  public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
    return toResponse(productService.update(id, request));
  }

  @DeleteMapping("/admin/products/{id}")
  public void delete(@PathVariable Long id) {
    productService.delete(id);
  }

  private ProductResponse toResponse(Product product) {
    return new ProductResponse(
      product.getId(),
      product.getName(),
      product.getDescription(),
      product.getPrice(),
      product.isActive(),
      product.getCreatedAt()
    );
  }
}
