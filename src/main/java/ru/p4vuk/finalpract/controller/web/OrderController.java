package ru.p4vuk.finalpract.controller.web;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import ru.p4vuk.finalpract.dto.CreateOrderRequest;
import ru.p4vuk.finalpract.dto.OrderDto;
import ru.p4vuk.finalpract.dto.OrderItemDto;
import ru.p4vuk.finalpract.dto.UserDto;
import ru.p4vuk.finalpract.entity.Order;

import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final RestTemplate restTemplate;

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String myOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        // Получаем ID текущего пользователя
        ResponseEntity<UserDto> userResponse = restTemplate.getForEntity(
                "/api/users/username/" + userDetails.getUsername(),
                UserDto.class
        );
        Long userId = userResponse.getBody().getId();

        ResponseEntity<List<OrderDto>> response = restTemplate.exchange(
                "/api/orders/user/" + userId,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<OrderDto>>() {}
        );
        model.addAttribute("orders", response.getBody());
        return "orders/my-orders";
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String allOrders(Model model) {
        ResponseEntity<List<OrderDto>> response = restTemplate.exchange(
                "/api/orders",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<OrderDto>>() {}
        );
        model.addAttribute("orders", response.getBody());
        return "orders/all-orders";
    }

    @GetMapping("/{id}")
    public String viewOrder(@PathVariable Long id, Model model) {
        ResponseEntity<OrderDto> response = restTemplate.getForEntity(
                "/api/orders/" + id,
                OrderDto.class
        );
        model.addAttribute("order", response.getBody());
        return "orders/view";
    }

    @GetMapping("/create/{productId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public String showCreateOrderForm(@PathVariable Long productId, Model model) {
        model.addAttribute("productId", productId);
        return "orders/create";
    }

    @GetMapping("/create")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public String showCreateForm(@RequestParam(required = false) Long productId, Model model) {
        if (productId != null) {
            model.addAttribute("productId", productId);
        }
        return "orders/create";
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public String createOrder(@AuthenticationPrincipal UserDetails userDetails,
                             @RequestParam Long productId,
                             @RequestParam Integer quantity,
                             Model model) {
        try {
            // Получаем ID текущего пользователя
            ResponseEntity<UserDto> userResponse = restTemplate.getForEntity(
                    "/api/users/username/" + userDetails.getUsername(),
                    UserDto.class
            );
            Long userId = userResponse.getBody().getId();

            // Создаем заказ
            OrderItemDto item = OrderItemDto.builder()
                    .productId(productId)
                    .quantity(quantity)
                    .build();

            CreateOrderRequest request = CreateOrderRequest.builder()
                    .userId(userId)
                    .items(List.of(item))
                    .build();

            restTemplate.postForEntity("/api/orders", request, OrderDto.class);
            return "redirect:/orders/my";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to create order: " + e.getMessage());
            model.addAttribute("productId", productId);
            return "orders/create";
        }
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        restTemplate.put("/api/orders/" + id + "/status?status=" + status, null);
        return "redirect:/orders/all";
    }
}
