package com.ecommerce.ecom.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.ecom.model.Category;

public interface CategoryRepo extends JpaRepository<Category, Long> {

}
