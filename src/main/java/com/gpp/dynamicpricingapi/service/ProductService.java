package com.gpp.dynamicpricingapi.service;

import com.gpp.dynamicpricingapi.dto.CategoryDTO;
import com.gpp.dynamicpricingapi.dto.ProductRequestDTO;
import com.gpp.dynamicpricingapi.dto.ProductResponseDTO;
import com.gpp.dynamicpricingapi.dto.VariantDTO;
import com.gpp.dynamicpricingapi.entity.Category;
import com.gpp.dynamicpricingapi.entity.Inventory;
import com.gpp.dynamicpricingapi.entity.Product;
import com.gpp.dynamicpricingapi.entity.Variant;
import com.gpp.dynamicpricingapi.exception.ResourceNotFoundException;
import com.gpp.dynamicpricingapi.repository.CategoryRepository;
import com.gpp.dynamicpricingapi.repository.InventoryRepository;
import com.gpp.dynamicpricingapi.repository.ProductRepository;
import com.gpp.dynamicpricingapi.repository.VariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;
import java.util.UUID;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final VariantRepository variantRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {
        Category category = null;
        if (requestDTO.categoryId() != null) {
            category = categoryRepository.findById(requestDTO.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + requestDTO.categoryId()));
        }

        Product product = new Product();
        product.setName(requestDTO.name());
        product.setDescription(requestDTO.description());
        product.setBasePrice(requestDTO.basePrice());
        product.setStatus(requestDTO.status());
        product.setCategory(category);

        product = productRepository.save(product);

        if (requestDTO.variants() != null) {
            for (VariantDTO variantDTO : requestDTO.variants()) {
                Variant variant = new Variant();
                variant.setProduct(product);
                variant.setSku(variantDTO.sku());
                variant.setPriceAdjustment(variantDTO.priceAdjustment());
                
                variant = variantRepository.save(variant);
                product.getVariants().add(variant);

                Inventory inventory = new Inventory();
                inventory.setVariant(variant);
                inventory.setStockQuantity(variantDTO.stockQuantity() != null ? variantDTO.stockQuantity() : 0);
                inventory.setReservedQuantity(0);

                inventoryRepository.save(inventory);
            }
        }

        return getProductById(product.getId());
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        return mapToProductResponseDTO(product);
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapToProductResponseDTO)
                .collect(Collectors.toList());
    }

    private ProductResponseDTO mapToProductResponseDTO(Product product) {
        CategoryDTO categoryDTO = null;
        if (product.getCategory() != null) {
            categoryDTO = new CategoryDTO(product.getCategory().getId(), product.getCategory().getName(), null); // Simplify for now
        }

        List<VariantDTO> variantDTOs = product.getVariants().stream().map(v -> {
            Inventory inv = inventoryRepository.findByVariant(v).orElse(null);
            Integer stock = inv != null ? inv.getStockQuantity() : 0;
            Integer reserved = inv != null ? inv.getReservedQuantity() : 0;
            Integer available = inv != null ? inv.getAvailableQuantity() : 0;

            return new VariantDTO(v.getId(), v.getSku(), stock, reserved, available, v.getPriceAdjustment());
        }).collect(Collectors.toList());

        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getBasePrice(),
                product.getStatus(),
                categoryDTO,
                variantDTOs
        );
    }
}
