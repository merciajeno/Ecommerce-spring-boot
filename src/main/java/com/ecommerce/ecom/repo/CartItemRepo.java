package com.ecommerce.ecom.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.ecom.model.CartItem;

public interface CartItemRepo extends JpaRepository<CartItem, Long>{

}
