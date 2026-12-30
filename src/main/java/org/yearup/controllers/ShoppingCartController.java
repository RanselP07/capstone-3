package org.yearup.controllers;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

// convert this class to a REST controller
@RestController
@RequestMapping("/cart")
// only logged-in users should have access to these actions
@PreAuthorize("hasRole('USER')")
public class ShoppingCartController
{
    // a shopping cart controller depends on the service layer
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }

    // each method in this controller requires a Principal object as a parameter
    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        // get the currently logged-in username
        String userName = principal.getName();
        // find database user by username
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // use the shoppingCartService to get all items in the cart and return the cart
        return shoppingCartService.getByUserId(userId);
    }

    // add a POST method to add a product to the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be added)
    @PostMapping("/products/{productId}")
    // return the updated cart with status 201 Created
    public ResponseEntity<ShoppingCart> addShoppingCartItems(Principal principal, @PathVariable int productId){
        // get the logged-in user's id so they can add items to their own cart
        int userId = userService.getIdByUsername(principal.getName());
        ShoppingCart addShoppingCart = this.shoppingCartService.addItemsBy(userId, productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(addShoppingCart);
    }

    // add a PUT method to update an existing product in the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be updated)
    @PutMapping("/products/{productId}")
    // the BODY should be a ShoppingCartItem - quantity is the only value that will be updated; return the cart (200 OK)
    public ResponseEntity<ShoppingCart> updateShoppingCartItem(Principal principal, @PathVariable int productId, @RequestBody ShoppingCartItem item){
        int userId = userService.getIdByUsername(principal.getName());

        // gets the user item from their cart and adjust the quantity of the product
        ShoppingCart savedCart;
        try {
            savedCart = this.shoppingCartService.updateItemsBy(userId, productId, item.getQuantity());
        } catch (EntityNotFoundException e){
            // return 404 if the item is not in the cart
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.status(HttpStatus.OK).body(savedCart);
    }

    // add a DELETE method to clear all products from the current users cart
    // https://localhost:8080/cart  - return the (now empty) cart so the front end can refresh it (200 OK)
    @DeleteMapping
    public ResponseEntity<ShoppingCart> deleteShoppingCartItems (Principal principal){
        int userId = userService.getIdByUsername(principal.getName());

        // deletes all of the user's items from the cart
        ShoppingCart deletedCart = this.shoppingCartService.deleteItemsBy(userId);
        return ResponseEntity.status(HttpStatus.OK).body(deletedCart);
    }

}
