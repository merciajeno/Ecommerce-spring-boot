package com.ecommerce.ecom.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;

@Entity
@Table(name = "cart")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Each cart belongs to one user
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
    private User user;

    
    // One cart has many cart items
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<CartItem> cartItems = new ArrayList<>();

    private Double totalAmount = 0.0;

    public Cart() {}

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

   public void addCartItem(CartItem cartItem)
   {
	   this.cartItems.add(cartItem);
	   this.totalAmount+=cartItem.getAmount();
	   
   }
   public void removeCartItem(CartItem cartItem)
   {
	   this.cartItems.remove(cartItem);
	   this.totalAmount-=cartItem.getAmount();
   }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    
}
