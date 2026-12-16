package com.example.ecommercebackend.builder;

import com.example.ecommercebackend.dto.ImageDetailDto;
import com.example.ecommercebackend.dto.ProductAdminDetailDto;
import com.example.ecommercebackend.dto.ProductCreateDto;
import com.example.ecommercebackend.dto.ProductDetailDto;
import com.example.ecommercebackend.dto.ProductSmallDto;
import com.example.ecommercebackend.dto.ProductTemplateDto;
import com.example.ecommercebackend.dto.SupplierDetailDto;
import com.example.ecommercebackend.dto.TagDetailDto;
import com.example.ecommercebackend.entity.Category;
import com.example.ecommercebackend.entity.Product;
import com.example.ecommercebackend.entity.ProductTemplate;
import com.example.ecommercebackend.entity.ProductType;
import com.example.ecommercebackend.entity.Admin;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ProductBuilder {

    public Product productCreateDtoToProduct(ProductCreateDto productCreateDto, Set<Category> categories, ProductType productType, String linkName, ProductTemplate productTemplate) {
        return new Product(
                productCreateDto.getName(),
                linkName,
                productCreateDto.getSalePrice(),
                productCreateDto.getComparePrice(),
                productCreateDto.getShortDescription(),
                productTemplate,
                categories,
                productCreateDto.getDescription(),
                productType,
                productCreateDto.getPublished(),
                productCreateDto.getTaxRate()
        );
    }

    public ProductSmallDto productToProductSmallDto(Product product) {
        ImageDetailDto imageDetailDto = null;
        if (product.getCoverImage() != null) {
            imageDetailDto = new ImageDetailDto(
                    product.getCoverImage().getId(),
                    product.getCoverImage().getUrl(),
                    product.getCoverImage().getResolution(),
                    product.getCoverImage().getName(),
                    product.getCoverImage().getUrl(),
                    0);
        }

        return new ProductSmallDto(
                product.getId(),
                product.getProductName(),
                product.getProductLinkName(),
                product.getShortDescription(),
                product.getSalePrice(),
                product.getComparePrice(),
                imageDetailDto
        );
    }

    public ProductDetailDto productToProductDetailDto(Product product) {
        ImageDetailDto coverImage = null;
        if (product.getCoverImage() != null) {
            coverImage = new ImageDetailDto(
                    product.getCoverImage().getId(),
                    product.getCoverImage().getUrl(),
                    product.getCoverImage().getResolution(),
                    product.getCoverImage().getName(),
                    product.getCoverImage().getUrl(),
                    0);
        }

        List<ImageDetailDto> productImages = new ArrayList<>();
        if (product.getProductImages() != null) {
            for (int i = 0; i < product.getProductImages().size(); i++) {
                productImages.add(
                        new ImageDetailDto(
                                product.getProductImages().get(i).getId(),
                                product.getProductImages().get(i).getUrl(),
                                product.getProductImages().get(i).getResolution(),
                                product.getProductImages().get(i).getName(),
                                product.getProductImages().get(i).getUrl(),
                                0));
            }
        }
        return new ProductDetailDto(
                product.getId(),
                product.getProductName(),
                product.getProductLinkName(),
                product.getShortDescription(),
                product.getProductDescription(),
                product.getSalePrice(),
                product.getComparePrice(),
                coverImage,
                productImages,
                product.getTaxRate()
        );
    }

    public ProductAdminDetailDto productToProductAdmindetailDto(Product product){
        ImageDetailDto coverImage = null;
        if (product.getCoverImage() != null) {
            coverImage = new ImageDetailDto(
                    product.getCoverImage().getId(),
                    product.getCoverImage().getUrl(),
                    product.getCoverImage().getResolution(),
                    product.getCoverImage().getName(),
                    product.getCoverImage().getUrl(),
                    0);
        }

        List<ImageDetailDto> productImages = new ArrayList<>();
        if (product.getProductImages() != null) {
            for (int i = 0; i < product.getProductImages().size(); i++) {
                productImages.add(
                        new ImageDetailDto(
                                product.getProductImages().get(i).getId(),
                                product.getProductImages().get(i).getUrl(),
                                product.getProductImages().get(i).getResolution(),
                                product.getProductImages().get(i).getName(),
                                product.getProductImages().get(i).getUrl(),
                                0));
            }
        }

        return new ProductAdminDetailDto(
                product.getId(),
                product.getProductName(),
                product.getProductLinkName(),
                product.getShortDescription(),
                product.getProductDescription(),
                product.getSalePrice(),
                product.getComparePrice(),
                coverImage,
                productImages,
                product.getSuppliers().stream().map(supp->{
                    return new SupplierDetailDto(supp.getId(),
                            supp.getSupplierName(),
                            supp.getCompany(),
                            supp.getPhoneNumber(),
                            supp.getAddressLine1(),
                            supp.getNote()
                    );
                }).collect(Collectors.toSet()),
                product.getTags().stream().map(tag->{
                    return new TagDetailDto(tag.getId(), tag.getTagName());
                }).collect(Collectors.toSet()),
                product.isDeleted(),
                product.getTaxRate(),
                product.getPublished()
                );
    }

}
