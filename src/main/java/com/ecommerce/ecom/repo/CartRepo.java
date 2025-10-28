package com.ecommerce.ecom.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.ecom.model.Cart;
import com.ecommerce.ecom.model.User;

public interface CartRepo extends JpaRepository<Cart, Long> {

	Optional<Cart> findByUser(User user);

}
