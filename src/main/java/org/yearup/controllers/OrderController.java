package org.yearup.controllers;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.yearup.models.Order;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
// url - http://localhost:8080/profile
@RequestMapping("/orders")
// only logged-in users should have access to these actions
@PreAuthorize("hasRole('USER')")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    // create an order from the user's cart
    @PostMapping
    public ResponseEntity<Order> checkout(Principal principal) {
        int userId = userService.getIdByUsername(principal.getName());
        Order savedOrder = null;
        try {
            savedOrder = orderService.checkout(userId);
            this.orderService.orderLine(userId);
        } catch (EntityNotFoundException e) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
    }
}
