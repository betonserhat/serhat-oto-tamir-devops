package com.example.ecommercebackend.builder;

import com.example.ecommercebackend.dto.ImageDetailDto;
import com.example.ecommercebackend.dto.CategoryCreateDto;
import com.example.ecommercebackend.dto.CategoryDetailDto;
import com.example.ecommercebackend.dto.CategoryDto;
import com.example.ecommercebackend.entity.Category;
import com.example.ecommercebackend.entity.Admin;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class CategoryBuilder {

    public Category CategoryCreateDtoToCategory(CategoryCreateDto categoryCreateDto) {
        return new Category(categoryCreateDto.getName(), categoryCreateDto.getDescription(), categoryCreateDto.active());
    }

    public CategoryDetailDto categoryToCategoryDetailDto(Category category) {
        ImageDetailDto imageDetailDto = null;
        if (category.getCoverImage() != null) {
            imageDetailDto=new ImageDetailDto(
                    category.getCoverImage().getId(),
                    category.getCoverImage().getName(),
                    category.getCoverImage().getResolution(),
                    category.getCoverImage().getName(),
                    category.getCoverImage().getUrl(),
                    0);
        }
        return new CategoryDetailDto(
                category.getId(),
                category.getCategoryName(),
                category.getCategoryLinkName(),
                category.getCategoryDescription(),
                imageDetailDto,
                category.isSubCategory(),
                category.isActive()
        );
    }

    public CategoryDto categoryToCategoryDto(Category category) {
        if (!category.isActive()) {
            return null; // aktif değilse komple ignore et
        }

        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setCategoryName(category.getCategoryName());
        dto.setCategoryLinkName(category.getCategoryLinkName());
        dto.setCategoryDescription(category.getCategoryDescription());

        // CoverImage DTO mapping
        if (category.getCoverImage() != null) {
            ImageDetailDto imageDto = new ImageDetailDto();
            imageDto.setId(category.getCoverImage().getId());
            imageDto.setUrl(category.getCoverImage().getUrl()); // varsayım: url alanı var
            dto.setCoverImage(imageDto);
        }

        dto.setSubCategory(category.isSubCategory());
        dto.setActive(category.isActive());

        // Recursive olarak alt kategoriler
        List<CategoryDto> subDtos = category.getSubCategories().stream()
                .map(this::categoryToCategoryDto)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(CategoryDto::getCategoryName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        dto.setSubCategories(subDtos);

        return dto;
    }


}
