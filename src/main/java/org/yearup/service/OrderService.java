package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class OrderService {

    // an order is built with the user's info and the items in the cart.
    // this is saved in the order and order_line_items tables and then the cart is cleared.
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;

    public OrderService(OrderRepository orderRepository, OrderLineItemRepository orderLineItemRepository, ShoppingCartService shoppingCartService, ProfileService profileService) {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
    }

    public Order checkout(int userId) {

        // get the user's cart and throw a BAD_REQUEST if its empty or if cart does not exist.
        ShoppingCart cart = this.shoppingCartService.getByUserId(userId);
        if (cart == null || cart.getItems().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        // charge $5.99 shipping for orders under $50, else it's FREE!!
        BigDecimal subtotal = cart.getTotal();
        BigDecimal threshold = new BigDecimal("50");
        BigDecimal shippingCost;

        if (subtotal.compareTo(threshold) < 0){
            shippingCost = BigDecimal.valueOf(5.99);
        } else {
            shippingCost = BigDecimal.ZERO;
        }

        // collecting the info to store it in a new order (mainly from profile)
        Profile profile = this.profileService.getByUserId(userId);

        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());
        order.setShippingAmount(shippingCost);

        return this.orderRepository.save(order);
    }

    public void orderLine(int userId) {
        // Grab each cart item, create the order line item, save each line item, then clear the cart.
        ShoppingCart cart = this.shoppingCartService.getByUserId(userId);
        Order order = checkout(userId);
        for (ShoppingCartItem item : cart.getItems().values()){
            OrderLineItem orderLineItem = new OrderLineItem();
            orderLineItem.setOrderId(order.getOrderId());
            orderLineItem.setProductId(item.getProductId());
            orderLineItem.setSalesPrice(item.getLineTotal());
            orderLineItem.setQuantity(item.getQuantity());
            orderLineItem.setDiscount(item.getDiscountPercent());

            this.orderLineItemRepository.save(orderLineItem);
        }

        this.shoppingCartService.deleteItemsBy(userId);
    }
}
