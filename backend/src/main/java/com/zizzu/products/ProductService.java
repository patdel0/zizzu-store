package com.zizzu.products;

import com.zizzu.products.dto.ProductRequest;
import com.zizzu.products.dto.ProductVariantRequest;
import com.zizzu.taxonomies.TaxonomyRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

/** API to execute CRUD operations on Endpoint calls. */
@Service
public class ProductService {

  private final ProductRepository productRepository;
  private final TaxonomyRepository taxonomyRepository;

  /** Inject both Product and Taxonomy repositories to be used within operations. */
  public ProductService(
      ProductRepository productRepository, TaxonomyRepository taxonomyRepository) {
    this.productRepository = productRepository;
    this.taxonomyRepository = taxonomyRepository;
  }

  /** Creates and returns a product to be used on POST method. */
  public Product create(@Valid @RequestBody ProductRequest request) {
    Product product = new Product();
    product.setName(request.name());
    product.setDetails(request.details());
    for (ProductVariantRequest variantRequest : request.variants()) {
      ProductVariant variant = new ProductVariant();
      variant.setPrice(variantRequest.price());
      variant.setQuantity(variantRequest.quantity());
      variant.setSize(variantRequest.size());
      variant.setColor(variantRequest.color());
      product.addVariant(variant);
    }
    if (request.taxonomyIds() != null) {
      taxonomyRepository.findAllById(request.taxonomyIds()).forEach(product::addTaxonomy);
    }
    return productRepository.save(product);
  }
}
