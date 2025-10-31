package ru.p4vuk.finalpract.controller.web;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestTemplate;
import ru.p4vuk.finalpract.dto.ProductDto;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final RestTemplate restTemplate;

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        try {
            ResponseEntity<List<ProductDto>> response = restTemplate.exchange(
                    "/api/products/available",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<ProductDto>>() {}
            );
            model.addAttribute("products", response.getBody());
        } catch (Exception e) {
            model.addAttribute("products", List.of());
        }
        return "home";
    }
}
