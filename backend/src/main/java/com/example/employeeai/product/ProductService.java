package com.example.employeeai.product;

import com.example.employeeai.exception.ApiException;
import com.example.employeeai.product.dto.ProductRequest;
import com.example.employeeai.product.dto.ProductResponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class ProductService {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final Path uploadDir;

    public ProductService(ProductRepository productRepository,
                          ProductMapper productMapper,
                          @Value("${app.product-upload-dir}") String uploadDir) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String query, Boolean active, Pageable pageable) {
        return productRepository.findAll(specification(query, active), pageable)
                .map(productMapper::toResponse);
    }

    @Cacheable(cacheNames = "productCatalog")
    @Transactional(readOnly = true)
    public List<ProductResponse> catalog() {
        return productRepository.findAll(specification(null, true)).stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return productMapper.toResponse(findById(id));
    }

    @CacheEvict(cacheNames = "productCatalog", allEntries = true)
    public ProductResponse create(ProductRequest request) {
        ensureUniqueSku(request.sku(), null);
        Product product = new Product();
        productMapper.updateEntity(product, request);
        return productMapper.toResponse(productRepository.save(product));
    }

    @CacheEvict(cacheNames = "productCatalog", allEntries = true)
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findById(id);
        ensureUniqueSku(request.sku(), id);
        productMapper.updateEntity(product, request);
        return productMapper.toResponse(productRepository.save(product));
    }

    @CacheEvict(cacheNames = "productCatalog", allEntries = true)
    public void deactivate(Long id) {
        Product product = findById(id);
        product.setActive(false);
        product.touch();
        productRepository.save(product);
    }

    @CacheEvict(cacheNames = "productCatalog", allEntries = true)
    public ProductResponse uploadImage(Long id, MultipartFile file) {
        Product product = findById(id);
        if (file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Product image is required");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only JPEG, PNG, and WEBP images are supported");
        }
        try {
            Files.createDirectories(uploadDir);
            String filename = product.getId() + "-" + UUID.randomUUID() + extensionFor(contentType);
            Path destination = uploadDir.resolve(filename).normalize();
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            product.setImageUrl("/uploads/product-images/" + filename);
            product.touch();
            return productMapper.toResponse(productRepository.save(product));
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save product image");
        }
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private void ensureUniqueSku(String sku, Long currentProductId) {
        productRepository.findBySkuIgnoreCase(sku.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(currentProductId)) {
                throw new ApiException(HttpStatus.CONFLICT, "Product SKU already exists");
            }
        });
    }

    private Specification<Product> specification(String query, Boolean active) {
        return (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (query != null && !query.isBlank()) {
                String like = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("sku")), like),
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("description")), like)
                ));
            }
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private String extensionFor(String contentType) {
        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
    }
}
