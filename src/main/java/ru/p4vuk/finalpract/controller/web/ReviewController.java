package ru.p4vuk.finalpract.controller.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import ru.p4vuk.finalpract.dto.ReviewDto;
import ru.p4vuk.finalpract.dto.UserDto;

import java.util.List;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final RestTemplate restTemplate;

    @GetMapping("/product/{productId}")
    public String productReviews(@PathVariable Long productId, Model model) {
        ResponseEntity<List<ReviewDto>> response = restTemplate.exchange(
                "/api/reviews/product/" + productId,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ReviewDto>>() {}
        );
        model.addAttribute("reviews", response.getBody());
        model.addAttribute("productId", productId);
        return "reviews/list";
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String myReviews(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        ResponseEntity<UserDto> userResponse = restTemplate.getForEntity(
                "/api/users/username/" + userDetails.getUsername(),
                UserDto.class
        );
        Long userId = userResponse.getBody().getId();

        ResponseEntity<List<ReviewDto>> response = restTemplate.exchange(
                "/api/reviews/user/" + userId,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ReviewDto>>() {}
        );
        model.addAttribute("reviews", response.getBody());
        return "reviews/my-reviews";
    }

    @GetMapping("/create/{productId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public String showCreateForm(@PathVariable Long productId, Model model) {
        ReviewDto review = new ReviewDto();
        review.setProductId(productId);
        model.addAttribute("review", review);
        model.addAttribute("productId", productId);
        return "reviews/create";
    }

    @PostMapping("/create/{productId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public String createReview(@AuthenticationPrincipal UserDetails userDetails,
                              @PathVariable Long productId,
                              @RequestParam Integer rating,
                              @RequestParam String comment,
                              Model model) {
        try {
            // Получаем ID текущего пользователя
            ResponseEntity<UserDto> userResponse = restTemplate.getForEntity(
                    "/api/users/username/" + userDetails.getUsername(),
                    UserDto.class
            );

            ReviewDto reviewDto = ReviewDto.builder()
                    .userId(userResponse.getBody().getId())
                    .productId(productId)
                    .rating(rating)
                    .comment(comment)
                    .build();

            restTemplate.postForEntity("/api/reviews", reviewDto, ReviewDto.class);
            return "redirect:/reviews/product/" + productId;
        } catch (Exception e) {
            model.addAttribute("error", "Failed to create review: " + e.getMessage());
            model.addAttribute("productId", productId);
            return "reviews/create";
        }
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String deleteReview(@PathVariable Long id, @RequestParam Long productId) {
        restTemplate.delete("/api/reviews/" + id);
        return "redirect:/reviews/product/" + productId;
    }
}
