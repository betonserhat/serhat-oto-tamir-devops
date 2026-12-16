package com.example.ecommercebackend.builder;

import com.example.ecommercebackend.dto.MerchantCreateDto;
import com.example.ecommercebackend.dto.MerchantUpdateDto;
import com.example.ecommercebackend.dto.AddressApiDto;
import com.example.ecommercebackend.dto.AddressCreateDto;
import com.example.ecommercebackend.entity.Country;
import com.example.ecommercebackend.entity.Address;
import com.example.ecommercebackend.entity.City;
import com.example.ecommercebackend.entity.District;
import org.springframework.stereotype.Component;

@Component
public class AddressBuilder {
    public Address addressCreateDtoToAddress(AddressCreateDto addressCreateDto, Country country, City city,District district,Boolean isReceiptAddress) {
        return new Address(
                addressCreateDto.getTitle(),
                country,
                addressCreateDto.getFirstName(),
                addressCreateDto.getLastName(),
                addressCreateDto.getUsername(),
                city,
                district,
                addressCreateDto.getAddressLine1(),
                addressCreateDto.getPostalCode(),
                addressCreateDto.getPhoneNo(),
                isReceiptAddress,
                true
        );
    }

    public Address addressApiDtoToAddress(AddressApiDto addressApiDto, Country country, MerchantCreateDto merchantCreateDto,City city,District district,Boolean isReceiptAddress) {
        return new Address(
                addressApiDto.getName(),
                country,
                merchantCreateDto.getFirstName(),
                merchantCreateDto.getLastName(),
                merchantCreateDto.getEmail(),
                city,
                district,
                merchantCreateDto.getAddressLine1(),
                merchantCreateDto.getPostalCode(),
                merchantCreateDto.getPhoneNo(),
                isReceiptAddress,
                true
        );
    }

    public Address addressApiDtoToAddress(AddressApiDto addressApiDto, Country country, MerchantUpdateDto merchantCreateDto, City city, District district,Boolean isReceiptAddress) {
        return new Address(
                addressApiDto.getName(),
                country,
                merchantCreateDto.getFirstName(),
                merchantCreateDto.getLastName(),
                merchantCreateDto.getEmail(),
                city,
                district,
                merchantCreateDto.getAddressLine1(),
                merchantCreateDto.getPostalCode(),
                merchantCreateDto.getPhoneNo(),
                isReceiptAddress,
                true
        );
    }
}
