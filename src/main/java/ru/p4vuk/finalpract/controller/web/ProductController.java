package ru.p4vuk.finalpract.controller.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import ru.p4vuk.finalpract.dto.CategoryDto;
import ru.p4vuk.finalpract.dto.ManufacturerDto;
import ru.p4vuk.finalpract.dto.MaterialDto;
import ru.p4vuk.finalpract.dto.ProductDto;

import java.util.List;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final RestTemplate restTemplate;

    @GetMapping
    public String listProducts(Model model) {
        ResponseEntity<List<ProductDto>> response = restTemplate.exchange(
                "/api/products",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ProductDto>>() {}
        );
        model.addAttribute("products", response.getBody());
        return "products/list";
    }

    @GetMapping("/{id}")
    public String viewProduct(@PathVariable Long id, Model model) {
        ResponseEntity<ProductDto> response = restTemplate.getForEntity(
                "/api/products/" + id,
                ProductDto.class
        );
        model.addAttribute("product", response.getBody());
        return "products/view";
    }

    @GetMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new ProductDto());
        loadFormData(model);
        return "products/form";
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String createProduct(@Valid @ModelAttribute("product") ProductDto productDto,
                               BindingResult result,
                               Model model) {
        if (result.hasErrors()) {
            loadFormData(model);
            return "products/form";
        }
        restTemplate.postForEntity("/api/products", productDto, ProductDto.class);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String showEditForm(@PathVariable Long id, Model model) {
        ResponseEntity<ProductDto> response = restTemplate.getForEntity(
                "/api/products/" + id,
                ProductDto.class
        );
        model.addAttribute("product", response.getBody());
        loadFormData(model);
        return "products/form";
    }

    @PostMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String updateProduct(@PathVariable Long id,
                               @Valid @ModelAttribute("product") ProductDto productDto,
                               BindingResult result,
                               Model model) {
        if (result.hasErrors()) {
            loadFormData(model);
            return "products/form";
        }
        restTemplate.put("/api/products/" + id, productDto);
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteProduct(@PathVariable Long id) {
        restTemplate.delete("/api/products/" + id);
        return "redirect:/products";
    }

    private void loadFormData(Model model) {
        ResponseEntity<List<CategoryDto>> categories = restTemplate.exchange(
                "/api/categories",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CategoryDto>>() {}
        );

        ResponseEntity<List<MaterialDto>> materials = restTemplate.exchange(
                "/api/materials",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<MaterialDto>>() {}
        );

        ResponseEntity<List<ManufacturerDto>> manufacturers = restTemplate.exchange(
                "/api/manufacturers",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ManufacturerDto>>() {}
        );

        model.addAttribute("categories", categories.getBody());
        model.addAttribute("materials", materials.getBody());
        model.addAttribute("manufacturers", manufacturers.getBody());
    }
}
