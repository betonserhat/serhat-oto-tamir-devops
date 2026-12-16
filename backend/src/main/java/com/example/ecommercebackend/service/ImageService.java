package com.example.ecommercebackend.service;

import com.example.ecommercebackend.dto.FileRequestDto;
import com.example.ecommercebackend.entity.Image;

public interface ImageService<T extends Image,R extends FileRequestDto> extends IFileService<T,R> {
    boolean isValidExtension(String extension);
}
