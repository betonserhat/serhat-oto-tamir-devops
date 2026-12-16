package com.example.ecommercebackend.service;

import jakarta.transaction.Transactional;
import com.example.ecommercebackend.anotation.NotNullParam;
import com.example.ecommercebackend.builder.MerchantBuilder;
import com.example.ecommercebackend.config.EncryptionUtils;
import com.example.ecommercebackend.dto.CoverImageRequestDto;
import com.example.ecommercebackend.dto.ImageDetailDto;
import com.example.ecommercebackend.dto.MerchantPublicDetailResponse;
import com.example.ecommercebackend.dto.MerchantCreateDto;
import com.example.ecommercebackend.dto.MerchantResponseDto;
import com.example.ecommercebackend.dto.MerchantUpdateDto;
import com.example.ecommercebackend.dto.AddressCreateDto;
import com.example.ecommercebackend.dto.AddressDetailDto;
import com.example.ecommercebackend.entity.CoverImage;
import com.example.ecommercebackend.entity.Merchant;
import com.example.ecommercebackend.entity.Address;
import com.example.ecommercebackend.exception.ExceptionMessage;
import com.example.ecommercebackend.exception.NotFoundException;
import com.example.ecommercebackend.repository.MerchantRepository;
import com.example.ecommercebackend.service.MerchantImageService;
import com.example.ecommercebackend.service.AddressService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MerchantService {
    private final MerchantRepository merchantRepository;
    private final MerchantBuilder merchantBuilder;
    private final AddressService addressService;
    private final MerchantImageService merchantImageService;

    public MerchantService(MerchantRepository merchantRepository, MerchantBuilder merchantBuilder, AddressService addressService, MerchantImageService merchantImageService) {
        this.merchantRepository = merchantRepository;
        this.addressService = addressService;
        this.merchantBuilder = merchantBuilder;
        this.merchantImageService = merchantImageService;
    }

    public MerchantResponseDto updateMerchant(MerchantUpdateDto merchantCreateDto) {
        Merchant merchant= getMerchant();
        AddressCreateDto addressCreateDto = new AddressCreateDto(
                merchantCreateDto.getTitle(),
                merchantCreateDto.getFirstName(),
                merchantCreateDto.getLastName(),
                merchantCreateDto.getEmail(),
                merchantCreateDto.getCountryName(),
                merchantCreateDto.getCityCode(),
                merchantCreateDto.getDistrictId(),
                merchantCreateDto.getAddressLine1(),
                merchantCreateDto.getPostalCode(),
                merchantCreateDto.getPhoneNo());
        addressService.updateAddressById(merchant.getAddress().getId(),addressCreateDto);

        merchant.setName(merchantCreateDto.getName());
        merchant.setPhoneNo(merchantCreateDto.getPhoneNo());
        merchant.setEmail(merchantCreateDto.getEmail());
        merchant.setEmailPassword(merchantCreateDto.getEmailPassword());
        merchant.setMinOrderAmount(merchantCreateDto.getMinOrderAmount());
        merchant.setShippingFee(merchantCreateDto.getShippingFee());
        merchant.setInstagram(merchantCreateDto.getInstagram());
        merchant.setInstagramLink(merchantCreateDto.getInstagramLink());
        merchant.setFooterDescription(merchantCreateDto.getFooterDescription());
        merchant.setOpenCloseHours(merchantCreateDto.getOpenCloseHours());

        return merchantBuilder.merchantToMerchantResponseDto(merchantRepository.save(merchant));
    }

    public Merchant getMerchant() {
        return merchantRepository.findAll().stream().findFirst().orElseThrow(() -> new NotFoundException("Merchant " + ExceptionMessage.NOT_FOUND.getMessage()));
    }
    public List<MerchantResponseDto> getMerchants() {
        return merchantRepository.findAll().stream().map(merchantBuilder::merchantToMerchantResponseDto).collect(Collectors.toList());
    }

    public ImageDetailDto updateCoverImage(MultipartFile file) {
        Merchant merchant = getMerchant();
        if (merchant.getCoverImage() != null) {
            merchantImageService.delete(merchant.getCoverImage().getId());
            merchant.setCoverImage(null);
            merchantRepository.save(merchant);
        }
        CoverImageRequestDto coverImageRequestDto = new CoverImageRequestDto(file);
        CoverImage coverImage = merchantImageService.save(coverImageRequestDto, merchant.getId());
        merchant.setCoverImage(coverImage);
        merchantRepository.save(merchant);
        return new ImageDetailDto(
                coverImage.getId(),
                coverImage.getName(),
                coverImage.getResolution(),
                coverImage.getName(),
                coverImage.getUrl(),
                0
        );
    }

    public void save(Merchant merchant) {
        merchantRepository.save(merchant);
    }


    public MerchantPublicDetailResponse getDetail() {
        return merchantBuilder.merchantToMerchantPublicDetailResponse(merchantRepository.findAll().stream().findFirst().get());
    }

}
