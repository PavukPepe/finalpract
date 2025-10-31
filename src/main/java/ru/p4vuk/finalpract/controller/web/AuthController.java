package ru.p4vuk.finalpract.controller.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import ru.p4vuk.finalpract.dto.RegisterRequest;
import ru.p4vuk.finalpract.dto.UserDto;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final RestTemplate restTemplate;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequest registerRequest,
                          BindingResult result,
                          Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            ResponseEntity<UserDto> response = restTemplate.postForEntity(
                    "/api/auth/register",
                    registerRequest,
                    UserDto.class
            );

            if (response.getStatusCode() == HttpStatus.CREATED) {
                return "redirect:/login?registered";
            }
        } catch (HttpClientErrorException e) {
            model.addAttribute("error", "Registration failed: " + e.getResponseBodyAsString());
            return "auth/register";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            return "auth/register";
        }

        return "auth/register";
    }
}
