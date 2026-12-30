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

            // get the product details by the product ID.
            Product product = this.productService.getById(productId);

            // create the ShoppingCartItem and store the product and the quantity
            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(product);
            item.setQuantity(row.getQuantity());

            // put the product in the cart map and use the product ID as the key
            cart.put(productId, item);
            shoppingCart.setItems(cart);
        }

        return shoppingCart;
    }

    // add additional methods here

    public ShoppingCart addItemsBy(int userId, int productId){
        CartItem exist = this.shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // if the product does not exist in the cart then add one.
        if (exist == null) {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(1);

            this.shoppingCartRepository.save(item);
        }

        // if it does exist in the cart the take the quantity and add 1 more.
        if (exist != null){
            exist.setQuantity(exist.getQuantity() + 1);
            this.shoppingCartRepository.save(exist);
        }

        return getByUserId(userId);
    }

    public ShoppingCart updateItemsBy(int userId, int productId, int quantity){
        CartItem exist = this.shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        // remove the item if quantity is 0 or less
        if (quantity <= 0){
            shoppingCartRepository.delete(exist);
        }

        // add the new quantity if it's greater than 0
        if (quantity > 0){
            exist.setQuantity(quantity);
            shoppingCartRepository.save(exist);
        }

        return getByUserId(userId);
    }

    public ShoppingCart deleteItemsBy(int userId) {
        // gets all the items in the user's cart and deletes it all
        List<CartItem> cartItems = this.shoppingCartRepository.findByUserId(userId);

        this.shoppingCartRepository.deleteAll(cartItems);

        return getByUserId(userId);
    }
}
