package com.ecommerce.ecom.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.ecom.model.Product;

public interface ProductRepo extends JpaRepository<Product,Long> {

}
