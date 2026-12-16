package com.example.ecommercebackend.controller;

import com.example.ecommercebackend.anotation.RateLimit;
import com.example.ecommercebackend.dto.ImageDetailDto;
import com.example.ecommercebackend.dto.MerchantPublicDetailResponse;
import com.example.ecommercebackend.dto.MerchantCreateDto;
import com.example.ecommercebackend.dto.MerchantResponseDto;
import com.example.ecommercebackend.dto.MerchantUpdateDto;
import com.example.ecommercebackend.dto.AddressCreateDto;
import com.example.ecommercebackend.dto.AddressDetailDto;
import com.example.ecommercebackend.entity.Merchant;
import com.example.ecommercebackend.service.MerchantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/merchant")
public class MerchantController {
    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }


    @PutMapping
    @RateLimit(limit = 2, duration = 1, unit = TimeUnit.SECONDS)
    public ResponseEntity<MerchantResponseDto> updateMerchant(@RequestBody MerchantUpdateDto merchantCreateDto) {
        return new ResponseEntity<>(merchantService.updateMerchant(merchantCreateDto),HttpStatus.OK);
    }

    @GetMapping
    @RateLimit(limit = 10, duration = 1, unit = TimeUnit.SECONDS)
    public ResponseEntity<List<MerchantResponseDto>> getMerchants() {
        return new ResponseEntity<>(merchantService.getMerchants(), HttpStatus.OK);
    }

    @GetMapping("/public-detail")
    public ResponseEntity<MerchantPublicDetailResponse> getDetail(){
        return new ResponseEntity<>(merchantService.getDetail(),HttpStatus.OK);
    }

    @PutMapping("/image")
    @RateLimit(limit = 2, duration = 1, unit = TimeUnit.SECONDS)
    public ResponseEntity<ImageDetailDto> updateCoverImage(@RequestParam("image") MultipartFile file) {
        return new ResponseEntity<>(merchantService.updateCoverImage(file), HttpStatus.OK);
    }
}
