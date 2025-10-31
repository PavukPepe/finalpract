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

import java.util.List;

@Controller
@RequestMapping("/categories")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class CategoryController {

    private final RestTemplate restTemplate;

    @GetMapping
    public String listCategories(Model model) {
        ResponseEntity<List<CategoryDto>> response = restTemplate.exchange(
                "/api/categories",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CategoryDto>>() {}
        );
        model.addAttribute("categories", response.getBody());
        return "categories/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new CategoryDto());
        return "categories/form";
    }

    @PostMapping("/create")
    public String createCategory(@Valid @ModelAttribute("category") CategoryDto categoryDto,
                                 BindingResult result) {
        if (result.hasErrors()) {
            return "categories/form";
        }
        restTemplate.postForEntity("/api/categories", categoryDto, CategoryDto.class);
        return "redirect:/categories";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        ResponseEntity<CategoryDto> response = restTemplate.getForEntity(
                "/api/categories/" + id,
                CategoryDto.class
        );
        model.addAttribute("category", response.getBody());
        return "categories/form";
    }

    @PostMapping("/edit/{id}")
    public String updateCategory(@PathVariable Long id,
                                @Valid @ModelAttribute("category") CategoryDto categoryDto,
                                BindingResult result) {
        if (result.hasErrors()) {
            return "categories/form";
        }
        restTemplate.put("/api/categories/" + id, categoryDto);
        return "redirect:/categories";
    }

    @PostMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        restTemplate.delete("/api/categories/" + id);
        return "redirect:/categories";
    }
}
