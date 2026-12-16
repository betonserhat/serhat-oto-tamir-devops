package com.example.ecommercebackend.service;

import com.example.ecommercebackend.builder.AddressBuilder;
import com.example.ecommercebackend.dto.MerchantCreateDto;
import com.example.ecommercebackend.dto.MerchantUpdateDto;
import com.example.ecommercebackend.dto.AddressApiDto;
import com.example.ecommercebackend.dto.AddressCreateDto;
import com.example.ecommercebackend.entity.Merchant;
import com.example.ecommercebackend.entity.Country;
import com.example.ecommercebackend.entity.Address;
import com.example.ecommercebackend.entity.City;
import com.example.ecommercebackend.entity.District;
import com.example.ecommercebackend.exception.BadRequestException;
import com.example.ecommercebackend.exception.ExceptionMessage;
import com.example.ecommercebackend.exception.NotFoundException;
import com.example.ecommercebackend.repository.MerchantRepository;
import com.example.ecommercebackend.repository.AddressRepository;
import com.example.ecommercebackend.service.CountryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Random;
import java.util.UUID;

@Service
public class AddressService {
    private static final Logger log = LoggerFactory.getLogger(AddressService.class);
    private final CountryService countryService;
    private final AddressRepository addressRepository;
    private final AddressBuilder addressBuilder;
    private final CityService cityService;
    private final DistrictService districtService;
    private final MerchantRepository merchantRepository;

    public AddressService(CountryService countryService, AddressRepository addressRepository, AddressBuilder addressBuilder, CityService cityService, DistrictService districtService, MerchantRepository merchantRepository) {
        this.countryService = countryService;
        this.addressRepository = addressRepository;
        this.addressBuilder = addressBuilder;
        this.cityService = cityService;
        this.districtService = districtService;
        this.merchantRepository = merchantRepository;
    }

    public Address createAddress(AddressCreateDto addressCreateDto,Boolean isReceiptAddress) {
        Country country = countryService.findCountryByUpperName(addressCreateDto.getCountryName());
        City city = cityService.findByCityCode(addressCreateDto.getCityCode());
        District district = districtService.findByDistrictId(addressCreateDto.getDistrictId());
        Address address = addressBuilder.addressCreateDtoToAddress(addressCreateDto,country,city,district,isReceiptAddress);
        return addressRepository.save(address);
    }

    public Address createAddress(AddressApiDto addressApiDto, MerchantCreateDto merchantCreateDto,Boolean isReceiptAddress) {
        Country country = countryService.findCountryByUpperName("TURKIYE");
        City city = cityService.findByCityCode(addressApiDto.getCityCode());
        District district = districtService.findByDistrictId(addressApiDto.getDistrictID());
        Address address = addressBuilder.addressApiDtoToAddress(addressApiDto,country,merchantCreateDto,city,district,isReceiptAddress);
        return addressRepository.save(address);
    }

    public Address createAddress(AddressApiDto addressApiDto, MerchantUpdateDto merchantCreateDto,Boolean isReceiptAddress) {
        Country country = countryService.findCountryByUpperName("TURKIYE");
        City city = cityService.findByCityCode(addressApiDto.getCityCode());
        District district = districtService.findByDistrictId(addressApiDto.getDistrictID());
        Address address = addressBuilder.addressApiDtoToAddress(addressApiDto,country,merchantCreateDto,city,district,isReceiptAddress);
        return addressRepository.save(address);
    }

    public Address findAddressById(Integer id) {
        return addressRepository.findById(id).orElseThrow(()-> new NotFoundException("Address "+ ExceptionMessage.NOT_FOUND.getMessage()));
    }

    public String deleteAddressById(Integer id) {
        Address address = findAddressById(id); // veya direkt repository.getById(id)
        addressRepository.delete(address);
        return "address deleted";
    }

    public Address updateAddressById(Integer id, AddressCreateDto addressCreateDto) {
        Address address = findAddressById(id);
        Country country = countryService.findCountryByUpperName(addressCreateDto.getCountryName());

        boolean isUpdated = false;

        if (!Objects.equals(address.getTitle(), addressCreateDto.getTitle())) {
            address.setTitle(addressCreateDto.getTitle());
            isUpdated = true;
        }
        if (!Objects.equals(address.getCountry().getIso3(), addressCreateDto.getCountryName())) {
            address.setCountry(country);
            isUpdated = true;
        }
        if (!Objects.equals(address.getCity().getCityCode(), addressCreateDto.getCityCode())) {
            City city = cityService.findByCityCode(addressCreateDto.getCityCode());
            address.setCity(city);
            isUpdated = true;
        }
        if (!Objects.equals(address.getDistrict().getDistrictId(), addressCreateDto.getDistrictId())) {
            District district = districtService.findByDistrictId(addressCreateDto.getDistrictId());
            address.setDistrict(district);
            isUpdated = true;
        }
        if (!Objects.equals(address.getAddressLine1(), addressCreateDto.getAddressLine1())) {
            address.setAddressLine1(addressCreateDto.getAddressLine1());
            isUpdated = true;
        }
        if (!Objects.equals(address.getUsername(), addressCreateDto.getUsername())) {
            address.setUsername(addressCreateDto.getUsername());
            isUpdated = true;
        }

        if (!Objects.equals(address.getPostalCode(), addressCreateDto.getPostalCode())) {
            address.setPostalCode(addressCreateDto.getPostalCode());
            isUpdated = true;
        }
        if (!Objects.equals(address.getPhoneNo(), addressCreateDto.getPhoneNo())) {
            address.setPhoneNo(addressCreateDto.getPhoneNo());
            isUpdated = true;
        }

        if (!isUpdated) {
            return address;
        }

        return addressRepository.save(address);
    }


    public City findByCityCode(String cityCode) {
        return cityService.findByCityCode(cityCode);
    }

    public District findByDistrictId(Integer districtId) {
        return districtService.findByDistrictId(districtId);
    }


    public Address save(Address address) {
        return addressRepository.save(address);
    }
}
