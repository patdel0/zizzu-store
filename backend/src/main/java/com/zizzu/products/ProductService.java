package com.zizzu.products;

import com.zizzu.products.dto.ProductRequest;
import com.zizzu.products.dto.ProductResponse;
import com.zizzu.products.dto.ProductVariantRequest;
import com.zizzu.taxonomies.TaxonomyRepository;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/** CRUD operations to be used by REST Endpoints. */
@Service
public class ProductService {

  private final ProductRepository productRepository;
  private final TaxonomyRepository taxonomyRepository;

  public void setProduct(Product product, ProductRequest request) {
    product.setName(request.name());
    product.setDetails(request.details());
  }
  public void setVariant(Product product, ProductRequest request) {
    product.getVariants().clear();
    for (ProductVariantRequest loopVariants : request.variants()){
    ProductVariant productVariant = new ProductVariant();
    productVariant.setPrice(loopVariants.price());
    productVariant.setQuantity(loopVariants.quantity());
    productVariant.setColor(loopVariants.color());
    productVariant.setSize(loopVariants.size());
    product.addVariant(productVariant);
    }
  }
  /** Inject both Product and Taxonomies repositories to be used on CRUD Operations. */
  public ProductService(
      ProductRepository productRepository, TaxonomyRepository taxonomyRepository) {
    this.productRepository = productRepository;
    this.taxonomyRepository = taxonomyRepository;
  }

  /** Product creation coupled with Variants. */
  public Product create(@Valid @RequestBody ProductRequest request) {
    Product product = new Product();
    setProduct(product, request);
    setVariant(product, request);
    if (request.taxonomyIds() != null) {
      taxonomyRepository.findAllById(request.taxonomyIds()).forEach(product::addTaxonomy);
    }
    return productRepository.save(product);
  }

  /**
   * Product update, where the entity is treated as a whole and will be updated accordingly. An
   * empty list of Variants, will result in a product with no variants.
   */
  public @ResponseBody Optional<ProductResponse> update(
      @PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
    Optional<Product> existing = productRepository.findById(id);
    return existing.map(
        product -> {
          product.setName(request.name());
          product.setDetails(request.details());
          product.getVariants().clear();
          for (ProductVariantRequest variantRequest : request.variants()) {
            ProductVariant variant = new ProductVariant();
            variant.setPrice(variantRequest.price());
            variant.setQuantity(variantRequest.quantity());
            variant.setSize(variantRequest.size());
            variant.setColor(variantRequest.color());
            product.addVariant(variant);
          }
          if (request.taxonomyIds() != null) {
            product.getTaxonomies().clear();
            taxonomyRepository.findAllById(request.taxonomyIds()).forEach(product::addTaxonomy);
          }
          return ProductResponse.from(productRepository.save(product));
        });
  }

  /** Fetch the entire Product list. */
  public @ResponseBody Iterable<ProductResponse> getAll(Integer taxonomyName, int page, int size) {
    if (taxonomyName != null) {
      return productRepository.findByTaxonomiesId(taxonomyName).stream()
          .map(ProductResponse::from)
          .toList();
    }
    Pageable pageable = PageRequest.of(page, size);
    return productRepository.findAll(pageable).stream().map(ProductResponse::from).toList();
  }

  /** Fetch the a single Product. */
  public @ResponseBody ResponseEntity<ProductResponse> getById(@PathVariable Integer id) {
    Optional<Product> existingProduct = productRepository.findById(id);
    return existingProduct
        .map(product -> ResponseEntity.ok(ProductResponse.from(product)))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }
}
