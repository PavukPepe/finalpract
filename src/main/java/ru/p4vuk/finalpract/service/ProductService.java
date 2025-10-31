package ru.p4vuk.finalpract.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.p4vuk.finalpract.dto.ProductDto;
import ru.p4vuk.finalpract.entity.Category;
import ru.p4vuk.finalpract.entity.Manufacturer;
import ru.p4vuk.finalpract.entity.Material;
import ru.p4vuk.finalpract.entity.Product;
import ru.p4vuk.finalpract.exception.BadRequestException;
import ru.p4vuk.finalpract.exception.ResourceNotFoundException;
import ru.p4vuk.finalpract.repository.CategoryRepository;
import ru.p4vuk.finalpract.repository.ManufacturerRepository;
import ru.p4vuk.finalpract.repository.MaterialRepository;
import ru.p4vuk.finalpract.repository.ProductRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final MaterialRepository materialRepository;
    private final ManufacturerRepository manufacturerRepository;

    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return convertToDto(product);
    }

    public List<ProductDto> getAvailableProducts() {
        return productRepository.findAvailableProducts().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ProductDto> searchProducts(String keyword) {
        return productRepository.searchByName(keyword).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        validateProduct(productDto);
        Product product = convertToEntity(productDto);
        Product saved = productRepository.save(product);
        return convertToDto(saved);
    }

    @Transactional
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        validateProduct(productDto);

        existing.setName(productDto.getName());
        existing.setDescription(productDto.getDescription());
        existing.setPrice(productDto.getPrice());
        existing.setStockQuantity(productDto.getStockQuantity());
        existing.setImageUrl(productDto.getImageUrl());

        Category category = categoryRepository.findById(productDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", productDto.getCategoryId()));
        existing.setCategory(category);

        Material material = materialRepository.findById(productDto.getMaterialId())
                .orElseThrow(() -> new ResourceNotFoundException("Material", productDto.getMaterialId()));
        existing.setMaterial(material);

        Manufacturer manufacturer = manufacturerRepository.findById(productDto.getManufacturerId())
                .orElseThrow(() -> new ResourceNotFoundException("Manufacturer", productDto.getManufacturerId()));
        existing.setManufacturer(manufacturer);

        Product updated = productRepository.save(existing);
        return convertToDto(updated);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", id);
        }
        productRepository.deleteById(id);
    }

    private void validateProduct(ProductDto productDto) {
        if (productDto.getPrice().doubleValue() <= 0) {
            throw new BadRequestException("Price must be greater than 0");
        }
        if (productDto.getStockQuantity() < 0) {
            throw new BadRequestException("Stock quantity cannot be negative");
        }
    }

    private ProductDto convertToDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .imageUrl(product.getImageUrl())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .materialId(product.getMaterial().getId())
                .materialName(product.getMaterial().getName())
                .manufacturerId(product.getManufacturer().getId())
                .manufacturerName(product.getManufacturer().getName())
                .build();
    }

    private Product convertToEntity(ProductDto dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", dto.getCategoryId()));
        Material material = materialRepository.findById(dto.getMaterialId())
                .orElseThrow(() -> new ResourceNotFoundException("Material", dto.getMaterialId()));
        Manufacturer manufacturer = manufacturerRepository.findById(dto.getManufacturerId())
                .orElseThrow(() -> new ResourceNotFoundException("Manufacturer", dto.getManufacturerId()));

        return Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .stockQuantity(dto.getStockQuantity())
                .imageUrl(dto.getImageUrl())
                .category(category)
                .material(material)
                .manufacturer(manufacturer)
                .build();
    }
}
