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
import ru.p4vuk.finalpract.dto.ManufacturerDto;

import java.util.List;

@Controller
@RequestMapping("/manufacturers")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ManufacturerController {

    private final RestTemplate restTemplate;

    @GetMapping
    public String listManufacturers(Model model) {
        ResponseEntity<List<ManufacturerDto>> response = restTemplate.exchange(
                "/api/manufacturers",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ManufacturerDto>>() {}
        );
        model.addAttribute("manufacturers", response.getBody());
        return "manufacturers/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("manufacturer", new ManufacturerDto());
        return "manufacturers/form";
    }

    @PostMapping("/create")
    public String createManufacturer(@Valid @ModelAttribute("manufacturer") ManufacturerDto manufacturerDto,
                                     BindingResult result) {
        if (result.hasErrors()) {
            return "manufacturers/form";
        }
        restTemplate.postForEntity("/api/manufacturers", manufacturerDto, ManufacturerDto.class);
        return "redirect:/manufacturers";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        ResponseEntity<ManufacturerDto> response = restTemplate.getForEntity(
                "/api/manufacturers/" + id,
                ManufacturerDto.class
        );
        model.addAttribute("manufacturer", response.getBody());
        return "manufacturers/form";
    }

    @PostMapping("/edit/{id}")
    public String updateManufacturer(@PathVariable Long id,
                                    @Valid @ModelAttribute("manufacturer") ManufacturerDto manufacturerDto,
                                    BindingResult result) {
        if (result.hasErrors()) {
            return "manufacturers/form";
        }
        restTemplate.put("/api/manufacturers/" + id, manufacturerDto);
        return "redirect:/manufacturers";
    }

    @PostMapping("/delete/{id}")
    public String deleteManufacturer(@PathVariable Long id) {
        restTemplate.delete("/api/manufacturers/" + id);
        return "redirect:/manufacturers";
    }
}
