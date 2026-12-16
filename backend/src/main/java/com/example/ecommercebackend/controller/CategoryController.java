package com.example.ecommercebackend.controller;

import com.example.ecommercebackend.anotation.RateLimit;
import com.example.ecommercebackend.dto.CategoryCreateDto;
import com.example.ecommercebackend.dto.CategoryDetailDto;
import com.example.ecommercebackend.dto.CategoryDto;
import com.example.ecommercebackend.dto.CategoryUpdateDto;
import com.example.ecommercebackend.entity.Category;
import com.example.ecommercebackend.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/category")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @RateLimit(limit = 2, duration = 1, unit = TimeUnit.SECONDS)
    @PostMapping
    public ResponseEntity<CategoryDetailDto> createCategory(@ModelAttribute CategoryCreateDto categoryCreateDto) {
        return new ResponseEntity<>(categoryService.createCategory(categoryCreateDto), HttpStatus.CREATED);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @GetMapping("/parent")
    public ResponseEntity<List<Category>> getCategoryParent() {
        return new ResponseEntity<>(categoryService.findParentCategories(), HttpStatus.OK);
    }

    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @GetMapping("/parent-v2")
    public ResponseEntity<List<CategoryDto>> getCategoryDtoParent() {
        return new ResponseEntity<>(categoryService.findParentCategoriesDto(), HttpStatus.OK);
    }


    @RateLimit(limit = 5, duration = 1, unit = TimeUnit.SECONDS)
    @GetMapping("/by-link-name")
    public ResponseEntity<CategoryDetailDto> getCategoryByLinkName(@RequestParam("linkName") String linkName) {
        return new ResponseEntity<>(categoryService.getCategoryByLinkName(linkName),HttpStatus.OK);
    }

    @RateLimit(limit = 2, duration = 1, unit = TimeUnit.SECONDS)
    @DeleteMapping
    public ResponseEntity<CategoryDetailDto> deleteCategory(@RequestParam(required = false) Integer id) {
        return new ResponseEntity<>(categoryService.deleteCategory(id),HttpStatus.OK);
    }

    @RateLimit(limit = 2, duration = 1, unit = TimeUnit.SECONDS)
    @PutMapping
    public ResponseEntity<CategoryDetailDto> updateCategory(@RequestBody(required = false) CategoryUpdateDto categoryUpdateDto){
        return new ResponseEntity<>(categoryService.updateCategory(categoryUpdateDto),HttpStatus.OK);
    }

    @RateLimit(limit = 2, duration = 1, unit = TimeUnit.SECONDS)
    @PutMapping("/image")
    public ResponseEntity<CategoryDetailDto> updateCategoryImage(@RequestParam(required = false) Integer id, @RequestParam(required = false) MultipartFile image) {
        return new ResponseEntity<>(categoryService.updateCategoryImage(id,image),HttpStatus.OK);
    }

    @RateLimit(limit = 2, duration = 1, unit = TimeUnit.SECONDS)
    @DeleteMapping("/image")
    public ResponseEntity<String> deleteCategoryImage(@RequestParam(required = false) Integer id) {
        return new ResponseEntity<>(categoryService.deleteCategoryImage(id),HttpStatus.OK);
    }

    @PutMapping("/change-active")
    public ResponseEntity<String> changeActive(@RequestParam(required = false) Integer categoryId,@RequestParam(required = false) Boolean active) {
        return new ResponseEntity<>(categoryService.changeActive(categoryId,active),HttpStatus.OK);
    }


}
