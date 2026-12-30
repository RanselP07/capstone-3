package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        // load the user's cart rows, look up each product, and build the ShoppingCart
        List<CartItem> cartItems = this.shoppingCartRepository.findByUserId(userId);
        ShoppingCart shoppingCart = new ShoppingCart();
        Map<Integer, ShoppingCartItem> cart = new HashMap<>();

        for (CartItem row : cartItems) {
            int productId = row.getProductId();

            Product product = this.productService.getById(productId);

            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(product);
            item.setQuantity(row.getQuantity());

            cart.put(productId, item);
            shoppingCart.setItems(cart);
        }

        return shoppingCart;
    }

    // add additional methods here

    public ShoppingCart addItemsBy(int userId, int productId){
        CartItem exist = this.shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (exist == null) {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(1);

            this.shoppingCartRepository.save(item);
        }

        if (exist != null){
            exist.setQuantity(exist.getQuantity() + 1);
            this.shoppingCartRepository.save(exist);
        }

        return getByUserId(userId);
    }

    public ShoppingCart updateItemsBy(int userId, int productId, int quantity){
        CartItem exist = this.shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (exist == null){
            return null;
        }

        if (quantity <= 0){
            shoppingCartRepository.delete(exist);
        }

        if (quantity > 0){
            exist.setQuantity(quantity);
            shoppingCartRepository.save(exist);
        }

        return getByUserId(userId);
    }

    public ShoppingCart deleteItemsBy(int userId) {
        List<CartItem> cartItems = this.shoppingCartRepository.findByUserId(userId);

        this.shoppingCartRepository.deleteAll(cartItems);

        return getByUserId(userId);
    }
}
