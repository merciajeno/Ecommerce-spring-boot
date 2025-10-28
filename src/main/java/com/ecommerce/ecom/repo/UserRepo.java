package com.ecommerce.ecom.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.ecom.model.User;

public interface UserRepo extends JpaRepository<User, Long> {

}
