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
import ru.p4vuk.finalpract.dto.MaterialDto;

import java.util.List;

@Controller
@RequestMapping("/materials")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class MaterialController {

    private final RestTemplate restTemplate;

    @GetMapping
    public String listMaterials(Model model) {
        ResponseEntity<List<MaterialDto>> response = restTemplate.exchange(
                "/api/materials",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<MaterialDto>>() {}
        );
        model.addAttribute("materials", response.getBody());
        return "materials/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("material", new MaterialDto());
        return "materials/form";
    }

    @PostMapping("/create")
    public String createMaterial(@Valid @ModelAttribute("material") MaterialDto materialDto,
                                 BindingResult result) {
        if (result.hasErrors()) {
            return "materials/form";
        }
        restTemplate.postForEntity("/api/materials", materialDto, MaterialDto.class);
        return "redirect:/materials";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        ResponseEntity<MaterialDto> response = restTemplate.getForEntity(
                "/api/materials/" + id,
                MaterialDto.class
        );
        model.addAttribute("material", response.getBody());
        return "materials/form";
    }

    @PostMapping("/edit/{id}")
    public String updateMaterial(@PathVariable Long id,
                                @Valid @ModelAttribute("material") MaterialDto materialDto,
                                BindingResult result) {
        if (result.hasErrors()) {
            return "materials/form";
        }
        restTemplate.put("/api/materials/" + id, materialDto);
        return "redirect:/materials";
    }

    @PostMapping("/delete/{id}")
    public String deleteMaterial(@PathVariable Long id) {
        restTemplate.delete("/api/materials/" + id);
        return "redirect:/materials";
    }
}
