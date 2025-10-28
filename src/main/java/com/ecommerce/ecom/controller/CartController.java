package com.ecommerce.ecom.controller;

import com.ecommerce.ecom.model.Cart;
import com.ecommerce.ecom.model.CartItem;
import com.ecommerce.ecom.model.Product;
import com.ecommerce.ecom.model.User;
import com.ecommerce.ecom.repo.CartItemRepo;
import com.ecommerce.ecom.repo.CartRepo;
import com.ecommerce.ecom.repo.ProductRepo;
import com.ecommerce.ecom.repo.UserRepo;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartRepo cartRepository;

    @Autowired
    private UserRepo userRepository;
    
    @Autowired
    private ProductRepo productRepository;

    @Autowired
    private CartItemRepo cartItemRepository;
    //  Create a new cart for a user
    @PostMapping("/{userId}")
    public Cart createCart(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<Cart> existingCart = cartRepository.findByUser(user);

        if (existingCart.isPresent()) {
            return existingCart.get();
        }

        Cart newCart = new Cart();
        newCart.setUser(user);
        newCart.setTotalAmount(0.0);

        return cartRepository.save(newCart);
    }
    
    @PutMapping("/{userId}/add")
    public Cart addProductToCart(
            @PathVariable Long userId,
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") int quantity) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Not enough stock for " + product.getName());
        }

        // Check if item already exists in cart
        Optional<CartItem> existingItemOpt = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            existingItem.setCount(existingItem.getCount() + quantity);
            existingItem.setAmount(existingItem.getProduct().getPrice() * existingItem.getCount());
            cart.setTotalAmount(cart.getTotalAmount() + (product.getPrice() * quantity));
        } else {
            CartItem newItem = new CartItem(product, quantity);
            newItem.setCart(cart);
            cart.addCartItem(newItem);
            cartItemRepository.save(newItem);
        }

        // Decrease stock
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        return cartRepository.save(cart);
    }

    // ➖ 3️⃣ Remove or reduce product from cart
    @DeleteMapping("/{userId}/remove")
    public Cart removeProductFromCart(
            @PathVariable Long userId,
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") int quantity) {

        // 1️⃣ Find user, cart, product
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // 2️⃣ Find existing cart item
        CartItem existingItem = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Product not in cart"));

        // 3️⃣ Adjust quantities
        if (existingItem.getCount() > quantity) {
            existingItem.setCount(existingItem.getCount() - quantity);
            existingItem.setAmount(existingItem.getProduct().getPrice() * existingItem.getCount());
            cart.setTotalAmount(cart.getTotalAmount() - (product.getPrice() * quantity));
        } else {
            // remove item completely
            cart.removeCartItem(existingItem);
            cartItemRepository.delete(existingItem);
            cart.setTotalAmount(cart.getTotalAmount() - existingItem.getAmount());
        }

        // 4️⃣ Restore stock quantity
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);

        // 5️⃣ Save and return updated cart
        Cart updatedCart = cartRepository.save(cart);
        updatedCart.setUser(null); // prevent circular reference for JSON
        return updatedCart;
    }


    // 🧾 4️⃣ Get user's cart
    @GetMapping("/{userId}")
    public Cart getUserCart(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
    }

    @PostMapping("/{userId}/checkout")
    public String checkout(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getCartItems().isEmpty()) {
            return "Your cart is empty!";
        }

        // ✅ Do NOT modify product stock here — it was already adjusted when adding/removing items.

        // Just clear cart items and reset total
        cart.getCartItems().clear();
        cart.setTotalAmount(0.0);
        cartRepository.save(cart);

        return "Checkout successful! 🎉 Your order has been placed.";
    }

}
