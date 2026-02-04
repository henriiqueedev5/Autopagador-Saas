package com.autopagador.service;

import com.autopagador.dto.ProductRequest;
import com.autopagador.entity.Product;
import com.autopagador.exception.ApiException;
import com.autopagador.repository.ProductRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
  private final ProductRepository productRepository;

  public ProductService(ProductRepository productRepository) {
    this.productRepository = productRepository;
  }

  public Product create(ProductRequest request) {
    Product product = new Product();
    product.setName(request.getName());
    product.setDescription(request.getDescription());
    product.setPrice(request.getPrice());
    product.setActive(request.isActive());
    return productRepository.save(product);
  }

  public List<Product> listActive() {
    return productRepository.findByActiveTrue();
  }

  public List<Product> listAll() {
    return productRepository.findAll();
  }

  public Product update(Long id, ProductRequest request) {
    Product product = getById(id);
    product.setName(request.getName());
    product.setDescription(request.getDescription());
    product.setPrice(request.getPrice());
    product.setActive(request.isActive());
    return productRepository.save(product);
  }

  public void delete(Long id) {
    Product product = getById(id);
    productRepository.delete(product);
  }

  public Product getById(Long id) {
    return productRepository.findById(id)
      .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
  }
}
