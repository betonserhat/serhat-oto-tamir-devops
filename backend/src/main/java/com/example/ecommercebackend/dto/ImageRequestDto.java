package com.example.ecommercebackend.dto;

import org.springframework.web.multipart.MultipartFile;

public class ImageRequestDto extends FileRequestDto {
    public ImageRequestDto(MultipartFile multipartFile) {
        super(multipartFile);
    }
}
