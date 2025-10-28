package com.ecommerce.ecom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ecom.model.Category;
import com.ecommerce.ecom.repo.CategoryRepo;

@RestController
public class CategoryController {

	@Autowired
	private CategoryRepo categoryRepo;
	
	@GetMapping("/api/public/category")
	public List<Category> getCategories()
	{
		return categoryRepo.findAll();
	}
	
	@PostMapping("/api/admin/category")
	public void createCategory(@RequestBody Category category)
	{
		categoryRepo.save(category);
	}
	
	@PutMapping("/api/admin/category")
	public ResponseEntity<String> updateCategory(@RequestBody Category category) throws Exception {
	    // Check if category exists
	    Category existingCategory = categoryRepo.findById(category.getCategoryId())
	            .orElseThrow(() -> new Exception("Category not found with id: " + category.getCategoryId()));

	    // Update fields (don’t just overwrite blindly)
	    existingCategory.setCategoryName(category.getCategoryName());
	   

	    categoryRepo.save(existingCategory);

	    return ResponseEntity.ok("Category updated successfully");
	}

	
	@DeleteMapping("/api/admin/category/{categoryId}")
	public void deleteCategory(@PathVariable Long categoryId) {
	    Category category = categoryRepo.findById(categoryId)
	            .orElseThrow(() -> new RuntimeException("Category not found with id: " + categoryId));

	    categoryRepo.delete(category);
	}

}
